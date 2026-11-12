package com.example.demo.Domain.Common.Repository;

import com.example.demo.Domain.Common.Entity.Signature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// =======================================
// 서명 키 Repository
// 서명 키 저장
// =======================================

@Repository
// [수정] Signature엔티티의 @Id 타입은 byte[]이므로 ID 제네릭도 byte[]로 일치(기존 Byte는)
// 서명 키 조회용
public interface SignatureRepository extends JpaRepository<Signature, byte[]>{

}
