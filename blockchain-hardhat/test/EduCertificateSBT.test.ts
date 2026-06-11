import { expect } from "chai";
import { ethers } from "hardhat";

describe("EduCertificateSBT", function () {
  async function deployFixture() {
    const [admin, issuer, student, attacker] = await ethers.getSigners();
    const Factory = await ethers.getContractFactory("EduCertificateSBT");
    const contract = await Factory.deploy(admin.address);
    await contract.waitForDeployment();
    await contract.grantRole(await contract.ISSUER_ROLE(), issuer.address);
    await contract.grantRole(await contract.REVOKER_ROLE(), issuer.address);
    return { contract, admin, issuer, student, attacker };
  }

  it("issues and verifies a certificate", async function () {
    const { contract, issuer, student } = await deployFixture();
    const uid = "EDU-2026-TEST001";
    const hash = ethers.keccak256(ethers.toUtf8Bytes("certificate-payload"));
    await expect(contract.connect(issuer).issueCertificate(uid, student.address, hash, "ipfs://cid"))
      .to.emit(contract, "CertificateIssued");
    const [valid, revoked, tokenId] = await contract.verifyCertificate(uid, hash);
    expect(valid).to.equal(true);
    expect(revoked).to.equal(false);
    expect(tokenId).to.equal(1n);
    expect(await contract.ownerOf(1)).to.equal(student.address);
  });

  it("blocks transfers because certificate is soulbound", async function () {
    const { contract, issuer, student, attacker } = await deployFixture();
    const uid = "EDU-2026-SBT001";
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await contract.connect(issuer).issueCertificate(uid, student.address, hash, "ipfs://cid");
    await expect(contract.connect(student).transferFrom(student.address, attacker.address, 1))
      .to.be.revertedWithCustomError(contract, "SoulboundTransferDisabled");
  });

  it("revokes a certificate", async function () {
    const { contract, issuer, student } = await deployFixture();
    const uid = "EDU-2026-REVOKE001";
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await contract.connect(issuer).issueCertificate(uid, student.address, hash, "ipfs://cid");
    await contract.connect(issuer).revokeCertificate(uid, "Wrong student information");
    const [valid, revoked] = await contract.verifyCertificate(uid, hash);
    expect(valid).to.equal(false);
    expect(revoked).to.equal(true);
  });

  it("prevents duplicate certificate UID and duplicate hash", async function () {
    const { contract, issuer, student } = await deployFixture();
    const uid = "EDU-2026-DUP001";
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await contract.connect(issuer).issueCertificate(uid, student.address, hash, "ipfs://cid");
    await expect(contract.connect(issuer).issueCertificate(uid, student.address, ethers.keccak256(ethers.toUtf8Bytes("another")), "ipfs://cid2"))
      .to.be.revertedWithCustomError(contract, "CertificateAlreadyExists");
    await expect(contract.connect(issuer).issueCertificate("EDU-2026-DUP002", student.address, hash, "ipfs://cid3"))
      .to.be.revertedWithCustomError(contract, "CertificateAlreadyExists");
  });

  it("rejects issuance by an account without issuer role", async function () {
    const { contract, attacker, student } = await deployFixture();
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await expect(contract.connect(attacker).issueCertificate("EDU-2026-NOISSUER", student.address, hash, "ipfs://cid"))
      .to.be.revertedWithCustomError(contract, "AccessControlUnauthorizedAccount");
  });

  it("rejects revocation by an account without revoker role", async function () {
    const { contract, issuer, student, attacker } = await deployFixture();
    const uid = "EDU-2026-NOREVOKE";
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await contract.connect(issuer).issueCertificate(uid, student.address, hash, "ipfs://cid");
    await expect(contract.connect(attacker).revokeCertificate(uid, "unauthorized"))
      .to.be.revertedWithCustomError(contract, "AccessControlUnauthorizedAccount");
  });

  it("blocks issuance while paused", async function () {
    const { contract, admin, issuer, student } = await deployFixture();
    await contract.connect(admin).pause();
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await expect(contract.connect(issuer).issueCertificate("EDU-2026-PAUSED01", student.address, hash, "ipfs://cid"))
      .to.be.revertedWithCustomError(contract, "EnforcedPause");
  });

  it("returns invalid when the expected hash is wrong", async function () {
    const { contract, issuer, student } = await deployFixture();
    const uid = "EDU-2026-WRONGHASH";
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await contract.connect(issuer).issueCertificate(uid, student.address, hash, "ipfs://cid");
    const [valid, revoked] = await contract.verifyCertificate(uid, ethers.keccak256(ethers.toUtf8Bytes("wrong")));
    expect(valid).to.equal(false);
    expect(revoked).to.equal(false);
  });

  it("validates required issuance inputs", async function () {
    const { contract, issuer, student } = await deployFixture();
    const hash = ethers.keccak256(ethers.toUtf8Bytes("payload"));
    await expect(contract.connect(issuer).issueCertificate("", student.address, hash, "ipfs://cid"))
      .to.be.revertedWithCustomError(contract, "EmptyCertificateUid");
    await expect(contract.connect(issuer).issueCertificate("EDU-2026-ZEROADDR", ethers.ZeroAddress, hash, "ipfs://cid"))
      .to.be.revertedWithCustomError(contract, "InvalidStudentAddress");
    await expect(contract.connect(issuer).issueCertificate("EDU-2026-ZEROHASH", student.address, ethers.ZeroHash, "ipfs://cid"))
      .to.be.revertedWithCustomError(contract, "EmptyCertificateHash");
    await expect(contract.connect(issuer).issueCertificate("EDU-2026-NOURI001", student.address, hash, ""))
      .to.be.revertedWithCustomError(contract, "EmptyMetadataUri");
  });
});
