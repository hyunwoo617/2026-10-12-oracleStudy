package com.sist.music;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

public class MusicDataCollection {
	private String[] url= {
			"https://www.genie.co.kr/chart/top200",
			"https://www.genie.co.kr/chart/genre?ditc=D&ymd=20261129&genrecode=M0100",
			"https://www.genie.co.kr/chart/genre?ditc=D&ymd=20261129&genrecode=M0200",
			"https://www.genie.co.kr/chart/genre?ditc=D&ymd=20261129&genrecode=M0300",
			"https://www.genie.co.kr/chart/genre?ditc=D&ymd=20261129&genrecode=M0107",
			"https://www.genie.co.kr/chart/genre?ditc=D&ymd=20261129&genrecode=M0500",
			"https://www.genie.co.kr/chart/genre?ditc=D&ymd=20261129&genrecode=M0600"
	};
	public void genie_music() {
		try {
			MusicDAO dao=MusicDAO.getInstance();
			for(int i=0;i<url.length;i++) {
				Document doc= Jsoup.connect(url[i]).get();
				// 태그 읽기 => <table class=""> <table id="">
				//                                 #
				// class / id => 구분자
				Elements title=doc.select("table.list-wrap a.title");
				Elements singer=doc.select("table.list-wrap a.artist");
				Elements album=doc.select("table.list-wrap a.albumtitle");
				Elements etc=doc.select("table.list-wrap span.rank");
				Elements poster=doc.select("table.list-wrap a.cover img");
				
				for(int j=0;j<title.size();j++) {
					System.out.println((i+1)+""
							+ title.get(j).text()+""
							+ singer.get(j).text()+""
							+ album.get(j).text()+""
							+ etc.get(j).text()+""
							+ poster.get(j).attr("src"));
					MusicVO vo=new MusicVO();
					vo.setCno(i+1);
					vo.setTitle(title.get(j).text());
					vo.setSinger(singer.get(j).text());
					vo.setAlbum(album.get(j).text());
					vo.setPoster(poster.get(j).attr("src"));
					String s=etc.get(j).text();
					String state="";
					int id=0;
					if(s.equals("유지")) {
						state="유지";
						id=0;
					} else {
						state=s.replaceAll("[가-힣]", "");
						id=Integer.parseInt(s.replaceAll("[^0-9]", ""));
					}
					vo.setState(state);
					vo.setIdcrement(id);
					// DB연동
					dao.genieInsert(vo);
					System.out.println("데이터수집 완료!");
					
					System.out.println("====================================");
				}
			}
		} catch(Exception ex) {
			
		}
	}
	// 멜론 / 레시피 / 맛집 .....
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		MusicDataCollection m=
				new MusicDataCollection();
		m.genie_music();
	}

}
