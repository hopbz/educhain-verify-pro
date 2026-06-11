import { ethers } from "hardhat";

async function main() {
  const [deployer] = await ethers.getSigners();
  console.log("Deploying with:", deployer.address);
  const Factory = await ethers.getContractFactory("EduCertificateSBT");
  const contract = await Factory.deploy(deployer.address);
  await contract.waitForDeployment();
  console.log("EduCertificateSBT deployed to:", await contract.getAddress());
  console.log("ISSUER_ROLE:", await contract.ISSUER_ROLE());
  console.log("REVOKER_ROLE:", await contract.REVOKER_ROLE());
}

main().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
