package com.sist.music;

import lombok.Data;

/*
 *  MNO           NUMBER         
	CNO           NUMBER         
	TITLE         VARCHAR2(2500) 
	SINGER        VARCHAR2(2000) 
	ALBUM         VARCHAR2(2000) 
	POSTER        VARCHAR2(300)  
	STATE         VARCHAR2(10)   
	IDCREMENT    NUMBER         
	KEY           VARCHAR2(50)
 */
@Data
public class MusicVO {
	private int mno,cno,idcrement;
	private String title,singer,album,poster,state,key;
}
