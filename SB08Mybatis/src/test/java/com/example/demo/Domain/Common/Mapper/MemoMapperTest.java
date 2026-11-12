package com.example.demo.Domain.Common.Mapper;

import com.example.demo.Domain.Common.Dtos.MemoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// =======================================
// 메모 매퍼 테스트
// 어노테이션 SQL, XML SQL, 동적 SQL 을 하나씩 실행해 확인
// =======================================

// 실행하려면 MySQL 의 testdb 에 tbl_memo 가 있어야 함(sql/schema.sql 참고)
@SpringBootTest
class MemoMapperTest {
    @Autowired
    private MemoMapper memoMapper;

    // t1 : 어노테이션 insert
    @Test
    public void t1(){
        memoMapper.insert(new MemoDTO(55L,"TITLE55","a@a.com","text55", LocalDateTime.now()));
    }
    // t2 : 어노테이션 update (text 만 수정)
    @Test
    public void t2(){
        memoMapper.update(new MemoDTO(55L,null,null,"text55!!!!", null));
    }
    // t3 : 어노테이션 delete
    @Test
    public void t3(){
        memoMapper.delete(55L);
    }

    // t4 : 어노테이션 전체 조회
    @Test
    public void t4(){
       List<MemoDTO> list  = memoMapper.selectALL();
       list.forEach(System.out::println);
    }

    // t5 : insert 후 @SelectKey 로 dto 의 id 가 채워지는지 확인(출력 전후 비교)
    @Test
    public void t5(){
        MemoDTO dto = new MemoDTO(null,"TITLE55","a@a.com","text55", LocalDateTime.now());
        System.out.println(dto);
        memoMapper.insert(dto);
        System.out.println(dto);
    }

    // t6 : @Results 결과 매핑
    @Test
    public void t6(){
        List<Map<String,Object>> list  = memoMapper.selectAllWithResultMap();
        list.forEach(System.out::println);
    }
    // t7 : ${type} 으로 컬럼을 바꿔 검색
    @Test
    public void t7(){
        List<MemoDTO> list  = memoMapper.selectAllContains("text","a");
        list.forEach(System.out::println);
    }

    // t8 : XML insert
    @Test
    public void t8(){
        memoMapper.insertXML(new MemoDTO(null,"TITLE88","a@a.com","text55", LocalDateTime.now()));
    }
    // t9 : XML update
    @Test
    public void t9(){
        memoMapper.updateXML(new MemoDTO(55L,null,null,"text55!!!!", null));
    }
    // t10 : XML delete
    @Test
    public void t10(){
        memoMapper.deleteXML(55L);
    }
    // t11 : XML 단건 조회
    @Test
    public void t11(){
        MemoDTO memoDTO = memoMapper.selectOneXML(19L);
        System.out.println(memoDTO);
    }
    // t12 : XML 전체 조회(DTO)
    @Test
    public void t12(){
        List<MemoDTO> list  = memoMapper.selectAllXML();
        list.forEach(System.out::println);
    }
    // t13 : XML 전체 조회(Map)
    @Test
    public void t13(){
        List< Map<String,Object> > list  = memoMapper.selectAllMapXML();
        list.forEach(System.out::println);
    }
    //
    // t14 : 동적 SQL if
    @Test
    public void t14(){
        Map<String,Object> param = new HashMap();
        param.put("type","text");
        param.put("keyword","a");
        List< Map<String,Object> > list =  memoMapper.selectAllIfXML(param);
        System.out.println("TOTAL : " + list.size());
        list.forEach(System.out::println);
    }
    // t15 : 동적 SQL choose
    @Test
    public void t15(){
        Map<String,Object> param = new HashMap();
        param.put("field","1");
        param.put("type","writer");
        param.put("keyword","a");
        List< Map<String,Object> > list =  memoMapper.selectAllChooseXML(param);
        System.out.println("TOTAL : " + list.size());
        list.forEach(System.out::println);
    }
    // t16 : 동적 SQL 여러 조건 and
    @Test
    public void t16(){
        Map<String,Object> param = new HashMap();
        param.put("field","3");
        param.put("type", Arrays.asList("text","writer"));
        param.put("keyword","a");
        List< Map<String,Object> > list =  memoMapper.selectAllIfAndXML(param);
        System.out.println("TOTAL : " + list.size());
        list.forEach(System.out::println);
    }
    // t17 : 동적 SQL foreach
    @Test
    public void t17(){
        Map<String,Object> param = new HashMap();
        param.put("fields", Arrays.asList("id","text","writer"));
        param.put("keyword","5");
        List< Map<String,Object> > list =  memoMapper.selectForEachAnd(param);
        System.out.println("TOTAL : " + list.size());
        list.forEach(System.out::println);
    }
}