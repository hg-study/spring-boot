package com.example.demo.Domain.Common.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

// =======================================
// 페이지 블럭
// Page 결과로 화면 아래의 페이지 번호 묶음을 계산
// =======================================

// 블럭 : 페이지 번호를 pagePerBlock(15)개씩 묶은 단위. 번호가 많을 때 이전/다음 버튼으로 블럭 단위로 이동함
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageBlock<E> {

    private PageDTO pageDto;
    private Page<E> page ;

    //블럭정보
    private int pagePerBlock;		//블럭에 표시할 페이지개수(15건 지정)
    private int totalBlock;			//totalpage / pagePerBlock
    private int nowBlock;			//현재페이지번호 /pagePerBlock

    //표시할 페이지(블럭에표시할 시작페이지-마지막페이지)
    private int startPage;
    private int endPage;

    //NextPrev 버튼 표시여부
    private boolean prev,next;

    public PageBlock(PageDTO pageDto , Page<E> page){
        this.pageDto = pageDto;
        this.page = page;
        // 전체 페이지 수
        int totalpage = page.getTotalPages();
        // 블럭 계산 : 전체 블럭 수와 현재 블럭 번호
        pagePerBlock=15;
        totalBlock = (int)Math.ceil( (1.0*totalpage) / pagePerBlock );
        nowBlock =  (int)Math.ceil ((1.0*(pageDto.getPageNo()+1)) / pagePerBlock);
        // 이전, 다음 버튼 표시 여부
        prev=nowBlock>1;
        next=nowBlock<totalBlock;
        
        // 블럭에 표시할 시작, 끝 페이지 번호 계산
        this.endPage = (nowBlock * pagePerBlock < totalpage) ? nowBlock * pagePerBlock : totalpage ;
        this.startPage=nowBlock * pagePerBlock - pagePerBlock + 1;
        
        // 페이지 번호가 0부터 시작하므로 1씩 줄임
        this.endPage+=-1;
        this.startPage+=-1;
    }
}
