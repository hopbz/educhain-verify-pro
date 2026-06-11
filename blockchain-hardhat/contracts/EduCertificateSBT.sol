// SPDX-License-Identifier: MIT
pragma solidity ^0.8.26;

import "@openzeppelin/contracts/token/ERC721/extensions/ERC721URIStorage.sol";
import "@openzeppelin/contracts/access/AccessControl.sol";
import "@openzeppelin/contracts/utils/Pausable.sol";
import "./IERC5192.sol";

contract EduCertificateSBT is ERC721URIStorage, AccessControl, Pausable, IERC5192 {
    bytes32 public constant ISSUER_ROLE = keccak256("ISSUER_ROLE");
    bytes32 public constant REVOKER_ROLE = keccak256("REVOKER_ROLE");

    uint256 private _nextTokenId = 1;

    struct CertificateRecord {
        string certificateUid;
        bytes32 certificateHash;
        string metadataUri;
        address issuer;
        address student;
        uint256 issuedAt;
        bool revoked;
        string revokeReason;
    }

    mapping(uint256 => CertificateRecord) private _records;
    mapping(string => uint256) private _uidToTokenId;
    mapping(bytes32 => bool) private _hashExists;

    event CertificateIssued(
        uint256 indexed tokenId,
        string indexed certificateUid,
        address indexed student,
        address issuer,
        bytes32 certificateHash,
        string metadataUri
    );
    event CertificateRevoked(uint256 indexed tokenId, string indexed certificateUid, string reason);

    error CertificateAlreadyExists();
    error CertificateNotFound();
    error CertificateRevokedAlready();
    error SoulboundTransferDisabled();
    error EmptyCertificateUid();
    error InvalidStudentAddress();
    error EmptyCertificateHash();
    error EmptyMetadataUri();

    constructor(address admin) ERC721("EduChain Certificate", "EDUCERT") {
        _grantRole(DEFAULT_ADMIN_ROLE, admin);
        _grantRole(ISSUER_ROLE, admin);
        _grantRole(REVOKER_ROLE, admin);
    }

    function issueCertificate(
        string calldata certificateUid,
        address student,
        bytes32 certificateHash,
        string calldata metadataUri
    ) external whenNotPaused onlyRole(ISSUER_ROLE) returns (uint256 tokenId) {
        if (bytes(certificateUid).length == 0) revert EmptyCertificateUid();
        if (student == address(0)) revert InvalidStudentAddress();
        if (certificateHash == bytes32(0)) revert EmptyCertificateHash();
        if (bytes(metadataUri).length == 0) revert EmptyMetadataUri();
        if (_uidToTokenId[certificateUid] != 0 || _hashExists[certificateHash]) revert CertificateAlreadyExists();
        tokenId = _nextTokenId++;
        _safeMint(student, tokenId);
        _setTokenURI(tokenId, metadataUri);
        _records[tokenId] = CertificateRecord({
            certificateUid: certificateUid,
            certificateHash: certificateHash,
            metadataUri: metadataUri,
            issuer: msg.sender,
            student: student,
            issuedAt: block.timestamp,
            revoked: false,
            revokeReason: ""
        });
        _uidToTokenId[certificateUid] = tokenId;
        _hashExists[certificateHash] = true;
        emit Locked(tokenId);
        emit CertificateIssued(tokenId, certificateUid, student, msg.sender, certificateHash, metadataUri);
    }

    function revokeCertificate(string calldata certificateUid, string calldata reason) external onlyRole(REVOKER_ROLE) {
        uint256 tokenId = _uidToTokenId[certificateUid];
        if (tokenId == 0) revert CertificateNotFound();
        CertificateRecord storage record = _records[tokenId];
        if (record.revoked) revert CertificateRevokedAlready();
        record.revoked = true;
        record.revokeReason = reason;
        emit CertificateRevoked(tokenId, certificateUid, reason);
    }

    function verifyCertificate(string calldata certificateUid, bytes32 expectedHash) external view returns (bool valid, bool revoked, uint256 tokenId) {
        tokenId = _uidToTokenId[certificateUid];
        if (tokenId == 0) return (false, false, 0);
        CertificateRecord memory record = _records[tokenId];
        return (record.certificateHash == expectedHash && !record.revoked, record.revoked, tokenId);
    }

    function getCertificateByUid(string calldata certificateUid) external view returns (CertificateRecord memory) {
        uint256 tokenId = _uidToTokenId[certificateUid];
        if (tokenId == 0) revert CertificateNotFound();
        return _records[tokenId];
    }

    function tokenIdOf(string calldata certificateUid) external view returns (uint256) {
        return _uidToTokenId[certificateUid];
    }

    function locked(uint256 tokenId) external view override returns (bool) {
        _requireOwned(tokenId);
        return true;
    }

    function pause() external onlyRole(DEFAULT_ADMIN_ROLE) { _pause(); }
    function unpause() external onlyRole(DEFAULT_ADMIN_ROLE) { _unpause(); }

    function _update(address to, uint256 tokenId, address auth) internal override returns (address) {
        address from = _ownerOf(tokenId);
        if (from != address(0) && to != address(0)) revert SoulboundTransferDisabled();
        return super._update(to, tokenId, auth);
    }

    function supportsInterface(bytes4 interfaceId)
        public
        view
        override(ERC721URIStorage, AccessControl)
        returns (bool)
    {
        return interfaceId == type(IERC5192).interfaceId || super.supportsInterface(interfaceId);
    }
}
