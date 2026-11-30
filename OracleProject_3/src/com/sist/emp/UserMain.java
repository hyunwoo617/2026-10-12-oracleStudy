package com.sist.emp;
import java.util.*;
// 1. 내장 함수 정리 209page ~ 221page 
// 2. Group By 정리 157page ~ 162page 
// 3. Having 정리 
// 시간 => 자바 정리 : 클래스 , 객체 , 메소드 , 메소드 호출 ...
// => JOIN (INNER , OUTER JOIN) 

public class UserMain {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
        Scanner scan=new Scanner(System.in);
        // 오라클 연결 
        EmpDAO dao=EmpDAO.getInstance();
        while(true)
        {
        	System.out.println("=========== Menu =========");
        	System.out.println("1. 사원 목록");
        	System.out.println("2. 사원 검색");
        	System.out.println("9. 종료");
        	System.out.println("==========================");
        	System.out.print("메뉴 입력:");
        	int menu=scan.nextInt();
        	
        	if(menu==9)
        	{
        		System.out.println("프로그램 종료");
        		break;
        	}
        	// 윈도우 / 브라우저 
        	else if(menu==1)
        	{
        		int total=dao.empTotalPage();
        		System.out.print("페이지 입력(1~"+total+"):");
        		int page=scan.nextInt();
        		List<EmpVO> list=dao.empListData(page);
        		for(EmpVO vo:list)
        		{
        			System.out.println(vo.getEmpno()+" "
        					+vo.getEname()+" "
        					+vo.getJob()+" "
        					+vo.getHiredate().toString()+" "
        					+vo.getSal());
        		}
        	}
        	else if(menu==2)
        	{
        		System.out.print("이름 입력:");
        		String name=scan.next();
        		List<EmpVO> list=dao.empFindData(name);
        		for(EmpVO vo:list)
        		{
        			System.out.println(vo.getEmpno()+" "
        					+vo.getEname()+" "
        					+vo.getJob()+" "
        					+vo.getHiredate().toString()+" "
        					+vo.getSal());
        		}
        	}
        }
	}

}
