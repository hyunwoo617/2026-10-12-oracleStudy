## 1일차 | 2026.11.24 (화) | 자바와 오라클 연동 (JDBC) / 관계 데이터 모델 / SELECT 기본

<details>
<summary><b>자바와 오라클 연결 순서</b></summary>

<br>

노트에는 연동을 네 단계로 적었다.

- 드라이버 등록은 한 번만 하면 되므로 생성자에서 한다.
- 오라클 연결에는 URL, 사용자 이름, 비밀번호가 필요하다.
- SQL 문장을 만들어서 전송한다.
- 실행 결과를 받아서 레코드를 한 줄씩 VO에 담는다.

`BookDAO`에 이 순서대로 메소드를 나눴다.

```java
private Connection conn;
private PreparedStatement ps;
private final String URL = "jdbc:oracle:thin:@localhost:1521:XE";

// 1. 드라이버 등록
public BookDAO(){
    try {
        Class.forName("oracle.jdbc.driver.OracleDriver");
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}

// 2. 연결
public void getConnection() {
    try {
        conn = DriverManager.getConnection(URL, "계정", "비밀번호");
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
```

</details>

<details>
<summary><b>Connection / PreparedStatement / ResultSet</b></summary>

<br>

노트에 적은 역할은 다음과 같다.

| 클래스 | 노트에 적은 역할 |
|---|---|
| Connection | 오라클 연결. `getConnection()` |
| PreparedStatement | SQL 문장을 보내고 실행 결과를 받는다. `prepareStatement()`로 전송하고 `executeQuery()`로 실행한 뒤 결과를 읽는다 |
| ResultSet | 오라클에서 가져온 데이터가 저장되는 곳. 커서의 위치를 바꿀 수 있다 |

`bookAllData()`에서는 SQL을 `prepareStatement`에 넘기고 `executeQuery()`로 결과를 받았다. 커서를 뒤로 움직이려고 `prepareStatement`에 `ResultSet.TYPE_SCROLL_INSENSITIVE`, `ResultSet.CONCUR_READ_ONLY`를 같이 넘겼다.

```java
String sql="SELECT bookname,bookid,publisher,price FROM book "
        + "WHERE publisher='굿스포츠'"
        + "ORDER BY price DESC";
ps=conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
ResultSet rs=ps.executeQuery();
rs.last();
while(rs.previous()) {
    System.out.println(
            rs.getInt("bookid")+" "
            +rs.getString("bookname")+" "
            +rs.getString("publisher")+" "
            +rs.getString("price")
    );
}
```

`rs.last()`로 마지막 행으로 간 다음 `rs.previous()`로 거꾸로 읽는다. SQL은 가격 내림차순(`DESC`)인데 거꾸로 읽으므로 출력은 가격이 작은 책부터 나온다.

</details>

<details>
<summary><b>VO 클래스와 오라클 데이터형</b></summary>

<br>

테이블 하나당 VO 클래스를 하나씩 만든다. 필요할 때 재사용한다. 롬복의 `@Data`를 붙여서 getter/setter를 만들었다.

```java
@Data
public class BookVo {
    private int bookid;
    private String bookname;
    private String publisher;
    private int price;
}

@Data
public class CustomerVo {
    private int custid;
    private String name;
    private String address;
    private String phone;
}
```

`CustomerVo` 주석에 적은 오라클 데이터형과 자바 데이터형의 짝은 다음과 같다.

| 오라클 | 자바 |
|---|---|
| CHAR / VARCHAR2 / CLOB | String |
| NUMBER | int / double |
| DATE | java.util.Date |
| TIMESTAMP | LocalDateTime |
| BLOB, BFILE | InputStream |

</details>

<details>
<summary><b>관계 데이터 모델 (chapter02.sql)</b></summary>

<br>

`chapter02.sql`은 파일 전체가 `/* */` 주석이고 노트만 들어 있다. 노트에 적은 내용은 다음과 같다.

- 릴레이션은 테이블 전체, 속성은 열(column), 튜플은 행(row)이다. 노트에는 열을 자바의 인스턴스 변수, 튜플을 객체에 빗대어 적었다.
- 스키마는 변하지 않는 설계도이고 인스턴스는 실제 데이터라고 적었다. `Member(id,name sex)`가 스키마, `aaa 홍길동 남자`가 인스턴스다.
- 릴레이션(테이블)의 특징은 이름이 유일하고, 속성값은 중복할 수 없고 하나의 값만 있고, 속성의 순서는 상관없고, 도메인은 데이터형 값을 가진다는 것이다.
- 키는 슈퍼키(튜플을 유일하게 구분), 후보키(최소성을 만족하는 슈퍼키), 기본키(후보키 중 대표), 대체키(후보키 중 기본키가 아닌 것), 외래키(다른 테이블 연결)로 나눴다.
- 무결성은 저장된 데이터가 정확하고 일관되게 유지되는 규칙이다. 참조 무결성은 외래키로 다른 테이블의 값을 참조하는 것이다. 노트의 예시는 학생 테이블에 없는 학번 4를 수강 테이블에 넣으면 오류가 나는 경우다.
- 오라클은 비절차적 언어라고 적었다. 자바는 3번에서 오류가 나면 종료되지만 오라클은 오류가 난 문장을 건너뛰고 다음으로 간다. 트랜잭션은 `COMMIT` / `ROLLBACK`이다.
- 관계 대수는 셀렉션(행 선택), 프로젝션(열 선택), 합집합, 교집합, 차집합, 조인, 디비전이다.

관계 대수를 SQL로 옮긴 예시도 노트에 있다. 이 부분은 주석 안이라 실행되지 않은 코드여서 따로 실행해서 확인했다. `emp`의 부서번호 10번은 13행이다.

```sql
-- 셀렉션
SELECT * FROM emp WHERE deptno=10;
-- 프로젝션
SELECT empno,ename,sal FROM emp;
-- 합집합
SELECT * FROM EMP WHERE deptno=10
UNION
SELECT * FROM EMP WHERE deptno=20;
```

| 연산 | 쿼리 | 따로 확인한 행 수 |
|---|---|---|
| 합집합 | `deptno=10 UNION deptno=20` | 26 |
| 교집합 | `deptno=10 INTERSECT deptno=20` | 0 |
| 차집합 | `deptno=10 MINUS deptno=20` | 13 |

조인은 종류만 노트에 적었다. 오라클 조인과 ANSI 조인이 있고 EQUI JOIN(NATURAL JOIN, JOIN USING), NON-EQUI-JOIN, OUTER(LEFT, RIGHT, FULL)로 나눈다.

</details>

<details>
<summary><b>SELECT 기본과 emp 테이블 (select_1.sql)</b></summary>

<br>

노트에는 SQL을 DQL, DML, DDL, DCL, TCL로 나눠 적었다.

| 구분 | 명령 |
|---|---|
| DQL | SELECT |
| DML | INSERT, UPDATE, DELETE |
| DDL | CREATE, ALTER, DROP |
| DCL | GRANT, REVOKE |
| TCL | COMMIT, ROLLBACK, SAVEPOINT |

`DESC emp`로 구조를 확인했다. 실제로 실행한 구조는 다음과 같다.

| 컬럼 | 타입 |
|---|---|
| EMPNO | NOT NULL NUMBER(4) |
| ENAME | NOT NULL VARCHAR2(20) |
| JOB | VARCHAR2(20) |
| HIREDATE | DATE |
| COMM | NUMBER(10,2) |
| SAL | NUMBER(10,2) |
| DEPTNO | NUMBER(2) |

노트에 적은 SELECT 주의점은 다음과 같다.

- 키워드는 대문자로 쓰는 것이 약속이다. 실제로 저장된 데이터는 대소문자를 구분한다(`KING`과 `king`은 다르다).
- 문장은 `;`으로 끝낸다.
- 문자와 날짜는 반드시 작은따옴표로 감싼다. 날짜 형식은 `YY/MM/DD`다.
- 중복 없는 데이터는 컬럼 앞에 `DISTINCT`를 쓴다. 자바의 Set과 같다고 적었다.
- 문자열 결합은 `||`다.
- `&`를 쓰면 자바의 Scanner처럼 입력을 받는다.
- 실행 순서는 FROM, WHERE, GROUP BY, HAVING, SELECT, ORDER BY다.

```sql
SELECT empno,ename,job,hiredate,sal FROM emp;
SELECT DISTINCT deptno FROM emp;
SELECT empno "사번",ename "이름",job "직위",hiredate "입사일",sal "연봉" FROM emp;
SELECT empno as 사번,ename as 이름 FROM emp;
SELECT ename||'는 이번 연봉은 '||sal||'입니다' FROM emp;
SELECT * FROM emp WHERE empno=&사번;
```

실행해서 확인한 결과는 다음과 같다. `emp`는 100행이고 `DISTINCT deptno`는 8행이다. 문자열 결합 쿼리의 앞 2행은 다음과 같다.

| 결과 |
|---|
| 김민준는 이번 연봉은 2800000입니다 |
| 이서준는 이번 연봉은 3200000입니다 |

</details>

<details>
<summary><b>연산자와 WHERE (chapter3.sql)</b></summary>

<br>

노트에 적은 연산자는 다음과 같다.

- 산술연산자는 `+ - * /`다. `%`는 없고 `MOD()`를 쓴다. 0으로 나누면 오류가 나고, 정수를 정수로 나눠도 실수가 나온다(5/2는 2.5). 테이블 없이 계산 결과만 볼 때는 `DUAL`을 쓴다.
- 비교연산자는 `=`, 같지 않다는 `<>`(권장), `!=`, `^=`, `<`, `>`, `<=`, `>=`다. 숫자, 문자, 날짜에 모두 적용된다.
- 논리연산자는 `AND`, `OR`, `NOT`이다. `&&`와 `||`는 쓰지 않는다. `||`는 문자열 결합이다.
- `BETWEEN ~ AND`는 범위다. 양쪽 값을 포함한다.
- `IN`은 OR가 여러 개일 때 간단하게 쓴다.
- `LIKE`는 `'A%'`(A로 시작), `'%A'`(A로 끝), `'%A%'`(A 포함), `'___A'`(`_`는 한 글자)다. 정규식은 `REGEXP_LIKE`다.
- NULL은 연산이 안 되고 `IS NULL`, `IS NOT NULL`로 비교한다.

```sql
SELECT 10+3,10-3,10*3,10/3 FROM DUAL;
SELECT TO_NUMBER('10')+'3','10'-3,'10'*'3',10/3 FROM DUAL;
SELECT ename,sal , comm , sal+NVL(comm,0), sal*12 FROM emp;
```

첫 쿼리 결과는 13, 7, 30, 3.3333...이다. 문자열 `'10'`, `'3'`도 오류 없이 계산됐다. 노트에는 자동 변환은 시간이 걸려서 느려지므로 가급적 쓰지 말고 `TO_NUMBER()`를 쓰라고 적었다.

`sal+NVL(comm,0)`은 comm이 NULL이면 0으로 바꿔서 더한다. 이서준은 sal 3200000, comm 200000이라 합계가 3400000이다. 노트에는 오라클에 행 단위 통계는 없고 열 단위 통계(sum, avg, max, min)만 있다고 적었다.

비교연산자를 `sal=3400000`으로 시험했다.

| 쿼리 | 행 수 |
|---|---|
| `sal=3400000` | 2 |
| `sal<>3400000`, `sal!=3400000`, `sal^=3400000` | 각각 98 |
| `sal<3400000` | 33 |
| `sal>3400000` | 65 |
| `sal<=3400000` | 35 |
| `sal>=3400000` | 67 |
| `comm IS NOT NULL` | 40 |

날짜와 문자도 같은 방식으로 비교했다.

| 쿼리 | 행 수 |
|---|---|
| `hiredate='20/07/22'` | 1 (조하준) |
| `hiredate<>'20/07/22'` | 99 |
| `hiredate<'20/07/22'` | 12 |
| `hiredate>'20/07/22'` | 87 |
| `hiredate<='20/07/22'` | 13 |
| `hiredate>='20/07/22'` | 88 |
| `ename='조하준'` | 1 |
| `ename<>'조하준'` | 99 |
| `ename<'조하준'` | 77 |
| `ename>'조하준'` | 22 |

2020년 입사자는 세 가지 방법으로 뽑았다.

```sql
SELECT * FROM emp WHERE hiredate>='20/01/01' AND hiredate<='20/12/31';
SELECT * FROM emp WHERE hiredate BETWEEN '20/01/01' AND '20/12/31';
SELECT * FROM emp WHERE hiredate LIKE '20%';
```

세 쿼리 모두 20행이 나왔다.

</details>

<details>
<summary><b>복합 조건과 ORDER BY (chapter3_1.sql)</b></summary>

<br>

노트에 적은 검색 연산자 정리는 다음과 같다.

- `BETWEEN`은 범위 검색, `IN`은 여러 값 검색, `LIKE`는 문자 패턴 검색이다.
- `NOT`은 조건 반대(`NOT IN`, `NOT LIKE`, `NOT BETWEEN`)다.
- `IS NULL`, `IS NOT NULL`은 NULL 검색이다.
- SELECT 형식은 `SELECT * 또는 컬럼 나열`, `FROM 테이블`이 필수이고, 그 뒤에 `WHERE`, `GROUP BY`, `HAVING`, `ORDER BY`가 선택으로 온다.
- `ORDER BY 컬럼 ASC 또는 DESC`에서 `ASC`는 올림차순, `DESC`는 내림차순이다. `ASC`는 생략할 수 있다.

노트 첫 줄에는 `@c:\oracleDev\zipcode`로 zipcode 데이터를 넣고 `select count(*) from zipcode;`로 건수를 확인한다고 적었다. 따로 `count(*)`를 실행하니 42625였다.

```sql
SELECT * FROM zipcode WHERE dong LIKE '서초%';
SELECT * FROM emp WHERE hiredate LIKE '25%' AND job='사원';
SELECT * FROM emp WHERE hiredate LIKE '20%' AND comm IS NOT NULL;
SELECT * FROM emp WHERE hiredate LIKE '20%' AND ename LIKE '김%';
```

| 쿼리 | 행 수 | 예 |
|---|---|---|
| `dong LIKE '서초%'` | 77 | 서초1동 |
| 25년 입사 + 직위가 사원 | 3 | 한예지, 신다혜, 송하영 |
| 20년 입사 + 성과급 있음 | 8 | 이서준, 정시우, 조하준, 임준서 등 |
| 20년 입사 + 김씨 | 2 | 김민준, 김서윤 |

정렬은 다음처럼 했다.

```sql
SELECT * FROM emp ORDER BY sal DESC;
SELECT * FROM emp ORDER BY deptno ASC;
SELECT * FROM emp ORDER BY hiredate;
SELECT * FROM emp ORDER BY 4;
SELECT * FROM emp ORDER BY 7,2 DESC;
```

- `ORDER BY sal DESC`의 첫 행은 급여 7000000인 권나은(1095)이다.
- `ORDER BY 4`는 4번째 컬럼인 `hiredate`로 정렬해서 `ORDER BY hiredate`와 첫 행이 같다(김민준, 2020-01-10).
- `ORDER BY 7,2 DESC`는 7번째 컬럼 `deptno`로 정렬하고 같은 부서 안에서 2번째 컬럼 `ename`을 내림차순으로 정렬한다. 첫 행들은 부서 10의 장지훈, 장수민, 장다은 순이다.

마지막에는 `DESC BOOK`, `DESC CUSTOMER`로 구조를 확인하고 `book`(110행), `customer`(105행)를 조회했다. 구조는 자바 쪽 `BookVo`, `CustomerVo` 필드와 같다.

</details>

<details>
<summary><b>실습</b></summary>

<br>

| 한 일 |
|---|
| `BookVo`, `CustomerVo`를 만들어 Book, Customer 테이블 컬럼을 필드로 옮겼다 |
| `BookDAO`에 드라이버 등록, 연결, 닫기 메소드를 만들었다 |
| `bookAllData()`로 출판사가 `굿스포츠`인 책을 가격 내림차순으로 조회했다 |
| `rs.last()`와 `rs.previous()`로 결과를 뒤에서부터 읽어 출력했다 |
| `select_1.sql`에서 `DESC emp`, 컬럼 선택, `DISTINCT`, 별칭, 문자열 결합을 실습했다 |
| `chapter3.sql`에서 산술, 비교, 날짜 비교, 문자 비교, `BETWEEN`, `LIKE`를 실습했다 |
| `chapter3_1.sql`에서 `zipcode`와 `emp`를 복합 조건으로 검색하고 `ORDER BY`를 실습했다 |

`BookDAO`를 직접 실행해서 확인한 결과는 다음과 같다. 출력은 10줄이었다.

| bookid | bookname | publisher | price |
|---|---|---|---|
| 1 | 축구의 역사 | 굿스포츠 | 7000 |
| 5 | 피겨 교본 | 굿스포츠 | 8000 |
| 41 | 축구 선수 훈련법 | 굿스포츠 | 14000 |
| 47 | 요가와 건강 | 굿스포츠 | 16000 |
| 25 | 배구 경기 전략 | 굿스포츠 | 17000 |
| 21 | 축구 전술의 이해 | 굿스포츠 | 18000 |
| 108 | 레저 스포츠 활동 | 굿스포츠 | 19000 |
| 101 | 스포츠 과학 개론 | 굿스포츠 | 22000 |
| 103 | 프로 골프의 세계 | 굿스포츠 | 26000 |
| 28 | 골프 실전 기술 | 굿스포츠 | 29000 |

</details>

<details>
<summary><b>더 알아볼 것</b></summary>

<br>

- `BookDAO.disConnection()`의 조건이 `if (conn == null) conn.close();`로 되어 있다. `conn`이 `null`일 때만 닫으려고 하므로 연결이 있으면 닫히지 않고, `null`이면 NullPointerException이 나는데 `catch`가 빈 블록이라 조용히 넘어간다. `!= null`이어야 하는지 코드를 읽고 판단한 것이며, 연결이 실제로 남는지는 따로 확인하지 못했다.
- `BookVo.java` 안 주석은 CUSTID, NAME, ADDRESS, PHONE이고 `CustomerVo.java` 안 주석은 BOOKID, BOOKNAME, PUBLISHER, PRICE다. 두 파일의 주석이 서로 바뀌어 있고, 필드는 각 클래스 이름에 맞게 되어 있다.
- `BookDAO.bookAllData()`의 SQL에서 `'굿스포츠'` 뒤에 공백이 없이 `ORDER BY`가 이어진다(`WHERE publisher='굿스포츠'ORDER BY price DESC`). 따로 실행해서 확인했을 때 오류 없이 10행이 나왔다.
- 같은 메소드에서 SQL은 `price DESC`인데 `rs.last()` 후 `rs.previous()`로 읽어서 출력이 가격 오름차순(7000부터 29000)이다. 노트나 코드에 이 순서를 의도했다는 설명은 없다.
- `price`는 `NUMBER(8)`이고 `BookVo.price`는 `int`인데, `bookAllData()`는 `rs.getString("price")`로 읽는다. `BookVo`는 만들었지만 이 메소드에서 쓰지 않고 바로 출력만 한다.
- `BookDAO`에는 계정과 비밀번호가 소스에 그대로 들어 있어서 README에는 `계정`, `비밀번호`로 바꿨다.
- `chapter02.sql`의 합집합 예시는 첫 `SELECT`에 `;`이 붙어 있다. 그대로 실행하면 `UNION SELECT * FROM EMP WHERE deptno=20`이 따로 실행되어 `ORA-00900: SQL 문이 부적합합니다` 오류가 난다. 이 예시는 주석 안이라 파일을 실행했을 때는 나타나지 않는다. 세미콜론을 빼고 따로 실행한 결과는 합집합 26행이다.
- `select_1.sql`의 `WHERE empno=&사번;`은 입력창이 필요해서 실행하지 못했다. 어떤 사번을 넣었을 때 어떻게 나오는지는 확인하지 못했다.
- `select_1.sql`의 `emp` 구조 노트에는 COMM을 "정수"라고 적었는데 `DESC emp`로 확인한 타입은 `NUMBER(10,2)`다. SAL도 `NUMBER(10,2)`이고 노트에는 "연봉"이라고 적었다.
- `chapter3.sql`에서 `hiredate LIKE '20%'`는 DATE 컬럼에 문자 패턴을 쓴 것이다. 따로 실행했을 때 `BETWEEN`과 같은 20행이 나왔다. 날짜 형식 설정이 다르면 결과가 달라지는지는 확인하지 못했다.
- `chapter3_1.sql`의 마지막 줄 `SELECT bookname,bookid,publisher,price FROM book`은 `;` 없이 파일이 끝난다. 따로 실행했을 때는 110행이 나왔다.
- `chapter02.sql` 노트에 조인 종류는 적었지만 이 파일에 조인 쿼리는 없다.

</details>

<details>
<summary><b>오늘 정리</b></summary>

<br>

- 자바에서 오라클을 쓰려면 드라이버 등록, 연결, SQL 전송, 결과 읽기 순서로 한다.
- 드라이버 등록은 생성자에서 한 번만 한다.
- `Connection`은 연결, `PreparedStatement`는 SQL 전송과 실행, `ResultSet`은 가져온 데이터를 담는다.
- `ResultSet`은 `rs.last()`, `rs.previous()`로 커서를 움직여 뒤에서부터 읽을 수 있다.
- 테이블 하나에 VO 하나를 만들고, 오라클 NUMBER는 int/double, VARCHAR2는 String으로 받는다.
- 릴레이션은 테이블, 속성은 열, 튜플은 행이다. 기본키와 외래키로 무결성과 참조 무결성을 지킨다.
- 관계 대수의 셀렉션은 `WHERE`, 프로젝션은 컬럼 나열, 합집합/교집합/차집합은 `UNION`/`INTERSECT`/`MINUS`다.
- SELECT 실행 순서는 FROM, WHERE, GROUP BY, HAVING, SELECT, ORDER BY다.
- 문자열 결합은 `||`, 같지 않다는 `<>`, NULL 비교는 `IS NULL`/`IS NOT NULL`이다.
- `sal+NVL(comm,0)`처럼 NULL을 0으로 바꿔서 계산한다.
- `ORDER BY`는 컬럼 번호로도 쓸 수 있고, `ORDER BY 7,2 DESC`는 7번 컬럼 정렬 후 2번 컬럼 내림차순이다.

</details>

---

## 2일차 | 2026.11.25 (수) | 연산자 정리 / 내장 함수 / 집계 함수 / JDBC 로그인

<details>
<summary><b>연산자 정리와 조건 검색 (chapter3_2.sql)</b></summary>

<br>

노트에 적은 연산자 정리는 다음과 같다.

- 산술연산자는 `+ - * /`다. `'3'+'5'`처럼 문자열도 자동으로 숫자로 바뀌지만(묵시적 형변환) 속도가 느려지는 것이 단점이라고 적었다. 정수/정수도 실수가 나온다(5/2=2.5).
- 비교연산자의 `=`는 `WHERE`에서는 "같다"이고 `UPDATE ... SET ename='Hong'`에서는 대입이다.
- 같지 않다는 `<>`(권장), `!=`, `^=`다.
- `BETWEEN ~ AND`는 양쪽 값을 포함하고 숫자, 날짜, 문자에 쓴다. `IN`은 같은 컬럼에서 여러 값을 찾는다.
- `NOT`은 `NOT IN`, `NOT BETWEEN`, `NOT LIKE`로 쓴다. NULL은 연산이 안 되므로 `IS NULL`, `IS NOT NULL`을 쓴다.
- `LIKE`에서 `%`는 개수 제한이 없는 여러 글자, `_`는 한 글자다.
- 노트 마지막에는 쓰임새를 적었다. 비교연산자는 로그인, 아이디 찾기, 상세보기에, `BETWEEN`은 페이지 나누기에, `IN`은 검색 필터링에, `LIKE`는 `%값%` 검색에 쓴다.

`emp`는 100행이다. 급여, 직위, 입사일 조건을 실행한 결과는 다음과 같다.

```sql
SELECT * FROM emp WHERE sal>=3000000;
SELECT ename,hiredate,job,sal FROM emp WHERE sal>=3000000;
SELECT * FROM emp WHERE job<>'사원';
SELECT * FROM emp WHERE hiredate<'21/01/01';
```

| 쿼리 | 행 수 |
|---|---|
| `sal>=3000000` | 92 |
| `job<>'사원'`, `job!='사원'`, `job^='사원'` | 각각 70 |
| `hiredate<'21/01/01'` | 20 |

21년에 입사한 사원은 네 가지 방법으로 뽑았다. 모두 20행이 나왔다.

```sql
SELECT * FROM emp WHERE hiredate BETWEEN '21/01/01' AND '21/12/31';
SELECT * FROM emp WHERE hiredate LIKE '21%';
SELECT * FROM emp WHERE TO_CHAR(hiredate,'YY')=21;
SELECT * FROM emp WHERE SUBSTR(hiredate,1,2)=21;
```

복합 조건, `IN`, NULL, 부정은 다음과 같다.

| 쿼리 | 행 수 | 예 |
|---|---|---|
| `deptno=10 OR job='과장'` | 28 | 김민준, 박도윤, 조하준 |
| `ename IN('안수빈','문채린','백유림')` | 3 | 안수빈, 문채린, 백유림 |
| `customer WHERE phone IS NULL` | 1 | 박세리 |
| `comm IS NOT NULL` | 40 | |
| `ename NOT IN(위 3명)` | 97 | |
| `hiredate NOT BETWEEN '21/01/01' AND '21/12/31'` | 80 | |
| `NOT (deptno=10 OR job='과장')` | 72 | |

`LIKE` 검색 결과는 다음과 같다.

| 쿼리 | 행 수 | 예 |
|---|---|---|
| `ename LIKE '강%'` | 3 | 강주원, 강예은, 강나현 |
| `ename LIKE '%원'` | 5 | 강주원, 심재원, 윤채원 등 |
| `ename LIKE '%채%'` | 5 | 윤채원, 문채린, 주은채 등 |
| `ename LIKE '_채%'` | 4 | 윤채원, 문채린, 이채은 등 |
| `ename LIKE '___'` | 100 | |

`'___'`는 이름이 세 글자인 사원이다. `emp`의 이름이 모두 세 글자라서 100행이 모두 나왔다.

</details>

<details>
<summary><b>정렬 ORDER BY (chapter3_2.sql)</b></summary>

<br>

노트에는 오라클에 저장된 데이터는 정렬이 안 되어 있다고 적었다. `ORDER BY`는 버블 정렬이라 속도가 느리고 인덱스로 바꾼다고 적었다. 노트에 적은 사용법은 다음과 같다.

- `ORDER BY 컬럼명|함수 ASC|DESC`에서 `ASC`는 생략할 수 있다.
- 컬럼 위치(번호)를 쓸 수 있다. `SELECT ename,empno,job,hiredate`에서 `ORDER BY 1`은 `ename` 정렬이다.
- `*`은 오라클에 저장된 순서다.
- 이중 정렬 예시는 `ORDER BY no ASC, val DESC`다. 노트에는 대댓글이 이런 정렬이라고 적었다. 같은 `no` 안에서 `val`이 큰 것이 앞에 온다.

이 부분은 파일 끝의 주석이라 쿼리는 없다.

</details>

<details>
<summary><b>단일행 함수 - 문자 (chapter03_3.sql)</b></summary>

<br>

노트에는 내장함수를 집계함수(컬럼 단위), 단일행 함수(row 단위), 사용자 정의 함수(5장)로 나눴다. 집계함수와 단일행 함수는 같이 쓸 수 없고, 같이 써야 하면 `GROUP BY`를 쓴다고 적었다.

이 파일의 실습에서는 `emp2` 테이블(14행, KING, BLAKE 등)을 썼다. 파일 맨 위에 `emp2`, `dept2`를 만드는 `CREATE TABLE`과 `INSERT`가 주석으로 들어 있다.

노트에 적은 문자 함수는 다음과 같다.

- `LENGTH`는 글자 수, `LENGTHB`는 바이트 수다. 한글은 한 글자에 3바이트라고 적었다.
- `UPPER`, `LOWER`, `INITCAP`(첫 글자만 대문자).
- `LPAD`, `RPAD`는 글자 수를 맞춰 왼쪽, 오른쪽을 채운다. 노트에는 아이디 찾기, 비밀번호 찾기에서 `hong`을 `ho**`로 보여 줄 때 쓴다고 적었다. 글자 수가 원래보다 작으면 잘린다.
- `REPLACE`는 문자를 바꾼다. 노트에는 크롤링한 이미지 URL 주소에서 `&`를 바꿀 때 쓴다고 적었다.
- `LTRIM`, `RTRIM`, `TRIM`은 지정한 문자를 제거한다.
- `ASCII()`는 문자를 숫자로, `CHR()`은 숫자를 문자로 바꾼다.
- `SUBSTR(문자열,시작위치,개수)`는 인덱스가 1번부터다. `INSTR(문자열,찾는 문자,시작번호,몇번째)`는 위치를 구한다.
- `CONCAT`은 문자열 결합이고 `||`와 같다. 노트에는 오라클은 `LIKE '%'||값||'%'`, MySQL은 `LIKE CONCAT('%',값,'%')`라고 적었다.

```sql
SELECT LENGTH('ABC'),LENGTHB('ABC'),LENGTH('홍길동'),LENGTHB('홍길동') FROM DUAL;
SELECT ename , LPAD(ename,7,'*'),RPAD(ename,7,'*') FROM emp2;
SELECT ename , LPAD(ename,3,'*'),RPAD(ename,3,'*') FROM emp2;
SELECT ename , REPLACE(ename,'A','K') FROM emp2;
SELECT 'HHHello OracleHHH',LTRIM('HHHello OracleHHH','H'),
       RTRIM('HHHello OracleHHH','H'), TRIM('H' FROM 'HHHello OracleHHH') FROM DUAL;
SELECT ASCII('1') , CHR(49) FROM DUAL;
SELECT hiredate,SUBSTR(hiredate,1,2) FROM emp;
SELECT 'ABCDEDG',INSTR('ABCDEDG','D',1,1), INSTR('ABCDEDG','D',-1,1) FROM DUAL;
```

실행한 결과는 다음과 같다.

| 함수 | 결과 |
|---|---|
| `LENGTH('ABC')`, `LENGTHB('ABC')` | 3, 3 |
| `LENGTH('홍길동')`, `LENGTHB('홍길동')` | 3, 9 |
| `ename`이 KING일 때 `UPPER`, `LOWER`, `INITCAP` | KING, king, King |
| `LPAD(ename,7,'*')`, `RPAD(ename,7,'*')` (KING) | `***KING`, `KING***` |
| `LPAD(ename,3,'*')`, `RPAD(ename,3,'*')` (KING) | KIN, KIN |
| `REPLACE(ename,'A','K')` (BLAKE) | BLKKE |
| `REPLACE(ename,'IN','PP')` (KING) | KPPG |
| `LTRIM`, `RTRIM`, `TRIM` (`' Hello Oracle '`) | 왼쪽 공백만, 오른쪽 공백만, 양쪽 공백 제거 |
| `LTRIM`, `RTRIM`, `TRIM` (`'HHHello OracleHHH'` 에서 `H`) | `ello OracleHHH`, `HHHello Oracle`, `ello Oracle` |
| `ASCII('1')`, `CHR(49)` | 49, 1 |
| `INSTR('ABCDEDG','D',1,1)`, `INSTR('ABCDEDG','D',1,2)` | 4, 6 |
| `INSTR('ABCDEDG','D',-1,1)` | 6 |

`SUBSTR(hiredate,1,2)`는 첫 행(2020-01-10)에서 `20`, `SUBSTR(hiredate,4,2)`는 `01`, `SUBSTR(hiredate,7,2)`는 `10`이 나왔다. 날짜 형식이 `YY/MM/DD`처럼 문자로 바뀐 뒤 잘리는 것이다. `WHERE SUBSTR(hiredate,1,2)=22`는 20행이다.

`INSTR`의 시작번호를 `-1`로 주면 뒤에서부터 찾는다. 노트에는 자바의 `indexOf`와 `lastIndexOf`에 빗댔다.

`CONCAT('Hello ','Oracle')`와 `'Hello '||'Oracle'`는 둘 다 `Hello Oracle`이다.

</details>

<details>
<summary><b>단일행 함수 - 숫자, 날짜, 변환, 기타 (chapter03_3.sql)</b></summary>

<br>

노트에 적은 숫자 함수는 `MOD`(나머지, `%`), `ROUND`(반올림), `CEIL`(올림), `TRUNC`(버림)이다. 날짜 함수는 `SYSDATE`(시스템 날짜+시간, `+1`, `-1`로 계산), `MONTHS_BETWEEN`(개월 수, 실수), `ADD_MONTHS`(적금, 연금, 보험), `NEXT_DAY`, `LAST_DAY`다. 변환 함수는 `TO_CHAR`(날짜, 숫자를 문자로), `TO_NUMBER`, `TO_DATE`(문자를 날짜로)다. 기타는 `NVL`(NULL을 다른 값으로), `CASE`(switch~case), `DECODE`(다중 if)다.

```sql
SELECT * FROM emp WHERE MOD(empno,2)<>0;
SELECT ROUND(123.5678,2),ROUND(123.5674,3) FROM DUAL;
SELECT TRUNC(123.5678,2),TRUNC(123.5674,3) FROM DUAL;
SELECT CEIL(1234.123) FROM DUAL;
SELECT COUNT(*) FROM book;
SELECT CEIL(COUNT(*)/10.0) FROM book;
```

| 쿼리 | 결과 |
|---|---|
| `MOD(empno,2)<>0` | 50행 |
| `ROUND(123.5678,2)`, `ROUND(123.5674,3)` | 123.57, 123.567 |
| `TRUNC(123.5678,2)`, `TRUNC(123.5674,3)` | 123.56, 123.567 |
| `CEIL(1234.123)` | 1235 |
| `COUNT(*)` (book) | 110 |
| `CEIL(COUNT(*)/10.0)` | 11 |

`CEIL(COUNT(*)/10.0)`는 총 페이지 수 계산이다. 책 110권을 한 페이지에 10권씩 보면 11페이지다.

날짜 함수는 다음과 같이 실행했다. `SYSDATE`는 실행한 시점(2026-11-30 17:35)의 값이라 노트를 쓴 날과 다르다.

```sql
SELECT SYSDATE , SYSDATE-1 , SYSDATE+1 FROM DUAL;
SELECT ename,hiredate,ROUND((MONTHS_BETWEEN(SYSDATE,hiredate)/12)) FROM emp;
SELECT ADD_MONTHS('26/10/12',7) FROM DUAL;
SELECT LAST_DAY(SYSDATE) FROM DUAL;
SELECT NEXT_DAY(SYSDATE,'목') FROM DUAL;
```

| 쿼리 | 결과 |
|---|---|
| `SYSDATE`, `SYSDATE-1`, `SYSDATE+1` | 2026-11-30, 2026-11-29, 2026-12-01 (시각 17:35:07) |
| `ROUND(MONTHS_BETWEEN(SYSDATE,hiredate)/12)` (김민준, 2020-01-10) | 7 |
| `ADD_MONTHS('26/10/12',7)` | 2027-05-12 |
| `LAST_DAY(SYSDATE)` | 2026-11-30 |
| `NEXT_DAY(SYSDATE,'목')` | 2026-12-03 |

변환 함수는 다음과 같다. 노트에는 날짜 포맷으로 `YYYY`, `MM`, `DD`, `HH24`, `MI`, `SS`를, 숫자 포맷으로 `99,999,999`를 적었다.

```sql
SELECT ename,hiredate,sal,
       TO_CHAR(hiredate,'YYYY-MM-DD HH24:MI:SS'),
       TO_CHAR(sal,'L999,999,999')
FROM emp;
SELECT TO_CHAR(TO_DATE('26/11/25','YY/MM/DD'),'YYYY"년" MM"월" DD"일"') FROM DUAL;
SELECT empno,ename,job,hiredate,sal,TO_CHAR(hiredate,'DAY') FROM emp;
SELECT ename,sal,comm,TO_CHAR(sal+NVL(comm,0),'L9,999,999,999') "총급여" FROM emp;
```

| 쿼리 | 결과 |
|---|---|
| 김민준 `TO_CHAR(hiredate,'YYYY-MM-DD HH24:MI:SS')` | 2020-01-10 00:00:00 |
| 김민준 `TO_CHAR(sal,'L999,999,999')` | ￦2,800,000 |
| `TO_CHAR(TO_DATE('26/11/25','YY/MM/DD'),'YYYY"년" MM"월" DD"일"')` | 2026년 11월 25일 |
| 김민준 `TO_CHAR(hiredate,'DAY')` | 금요일 |
| 이서준 `총급여` (sal 3200000, comm 200000) | ￦3,400,000 |

`L`을 포맷에 쓰면 통화 기호가 앞에 붙는다. 이 환경에서는 `￦`로 나왔다.

기타 함수는 다음과 같다. `NVL`의 값은 컬럼 데이터형과 일치해야 한다고 적었다. 그래서 `comm`(숫자)을 `'없음'`으로 바꿀 때 `TO_CHAR(comm)`으로 먼저 문자로 바꿨다.

```sql
SELECT zipcode,sido,gugun,dong,NVL(bunji,' ') FROM zipcode;
SELECT ename,sal,NVL(TO_CHAR(comm),'없음') FROM emp;
SELECT ename,deptno,
       CASE
        WHEN deptno=10 THEN '영업부'
        WHEN deptno=20 THEN '개발부'
        WHEN deptno=30 THEN '자재부'
        WHEN deptno=40 THEN '총무부'
        WHEN deptno=50 THEN '기획부'
        ELSE '신입'
       END as job
FROM emp;
SELECT ename,deptno,DECODE(deptno,10,'영업부',20,'개발부',30,'기획부',
                                  40,'비서부',50,'총무부','자제부') as job
FROM emp;
```

- `zipcode`는 42625행이다.
- 김민준 `NVL(TO_CHAR(comm),'없음')`은 `없음`, 이서준은 `200000`이다.
- 노트에는 `DECODE`는 값 하나를 단순 비교하고 가독성이 낮고, `CASE`는 모든 조건 연산이 가능하고 가독성이 좋다고 적었다.

</details>

<details>
<summary><b>집계 함수와 순위 (chapter03_3.sql)</b></summary>

<br>

노트에 적은 집계 함수는 다음과 같다.

- `COUNT(컬럼)`은 NULL을 제외하고, `COUNT(*)`는 행 수다. 노트에는 `COUNT(*)`를 "NULL을 포함"이라고 적었다. 쓰임새는 로그인, 아이디 중복, 장바구니, 검색 건수다.
- `MAX`, `MIN`은 최대, 최소다. 자동 증가 번호에 쓴다고 적었다.
- `AVG`는 평균, `SUM`은 총합이다.
- `RANK`는 동점이면 순위를 건너뛰고(1 2 2 4), `DENSE_RANK`는 건너뛰지 않는다(1 2 2 3).

```sql
SELECT COUNT(*) FROM emp;
SELECT COUNT(COMM) FROM emp;
SELECT COUNT(DISTINCT deptno) FROM emp;
SELECT TO_CHAR(AVG(sal),'9,999,999') FROM emp;
SELECT TO_CHAR(SUM(sal),'9,999,999,999') FROM emp;
SELECT MIN(sal) , MAX(sal) FROM emp;
SELECT empno,ename,sal,hiredate,job,
       RANK() OVER(ORDER BY sal DESC) as rank
FROM emp;
```

| 쿼리 | 결과 |
|---|---|
| `COUNT(*)` | 100 |
| `COUNT(COMM)` | 40 |
| `COUNT(DISTINCT deptno)` | 8 |
| `AVG(sal)` | 4,514,000 |
| `SUM(sal)` | 451,400,000 |
| `MIN(sal)`, `MAX(sal)` | 2800000, 7000000 |

`RANK()`와 `DENSE_RANK()`의 앞 3행은 다음과 같다. 권나은과 차승민이 급여 7000000으로 같아서 1등이 둘이다.

| ename | sal | RANK | DENSE_RANK |
|---|---|---|---|
| 권나은 | 7000000 | 1 | 1 |
| 차승민 | 7000000 | 1 | 1 |
| 차유정 | 6900000 | 3 | 2 |

</details>

<details>
<summary><b>JDBC 로그인과 사원 목록 (OracleProject_2)</b></summary>

<br>

`com.sist.emp` 패키지에 `EmpDAO`, `EmpVO`, `DeptVO`와 Swing 화면 `Login`, `EmpList`, `UserMain`을 만들었다. `UserMain`은 `CardLayout`으로 로그인 화면과 목록 화면을 바꾼다.

`EmpDAO`는 싱글턴이다. 노트에는 메모리를 한 개만 쓰기 위해서라고 적었다. 정적 변수에 인스턴스를 두고 `newInstance()`로 가져온다.

```java
private static EmpDAO dao;
public static EmpDAO newInstance()
{
    if(dao==null)
        dao=new EmpDAO();
    return dao;
}
```

로그인은 `isLogin(int empno,String ename)`에서 처리한다. SQL의 `?`는 미리 SQL 문장을 오라클로 보내고 나중에 값을 채우는 방식이고, SQL Injection(해킹)을 막기 위한 것이라고 적었다. 결과는 문자열로 돌려준다.

```java
String sql="SELECT COUNT(*) FROM emp WHERE empno=?";
ps=conn.prepareStatement(sql);
ps.setInt(1, empno);
ResultSet rs=ps.executeQuery();
rs.next();
int count=rs.getInt(1);
```

- 사번이 없으면(`count==0`) `NOSABUN`.
- 사번이 있으면 `SELECT ename FROM emp WHERE empno=?`로 이름을 가져와서 같으면 `OK`, 다르면 `NONAME`이다.

`UserMain.actionPerformed()`에서는 결과에 따라 "사번이 없습니다", "이름이 없습니다", "로그인 되었습니다" 메시지를 띄운다. 로그인되면 `empAllData()`로 `emp`를 입사일순(`ORDER BY hiredate`)으로 가져와 `JTable`에 한 줄씩 넣고 `card.show(getContentPane(), "LIST")`로 목록 화면으로 바꾼다.

`EmpDAO`를 직접 호출해서 확인한 결과는 다음과 같다. Swing 화면은 실행하지 않았다.

| 호출 | 결과 |
|---|---|
| `isLogin(1001,"김민준")` | OK |
| `isLogin(1001,"홍길동")` | NONAME |
| `isLogin(9999,"김민준")` | NOSABUN |
| `empAllData()` | 100건. 첫 건 1001 김민준(2020-01-10), 마지막 건 1100 홍다솜(2025-10-28) |

</details>

<details>
<summary><b>실습</b></summary>

<br>

| 한 일 |
|---|
| `chapter3_2.sql`에서 비교, `BETWEEN`, `IN`, `NULL`, `NOT`, `LIKE` 조건으로 `emp`, `customer`를 검색했다 |
| 21년 입사자를 `BETWEEN`, `LIKE`, `TO_CHAR`, `SUBSTR` 네 가지로 뽑아 비교했다 |
| `chapter03_3.sql`에서 `emp2`로 문자 함수(`LENGTH`, `UPPER`, `LPAD`, `REPLACE`, `TRIM`, `INSTR`)를 실습했다 |
| `ROUND`, `TRUNC`, `CEIL`, `MOD`로 숫자를 계산하고 총 페이지 수를 구했다 |
| `SYSDATE`, `MONTHS_BETWEEN`, `ADD_MONTHS`, `LAST_DAY`, `NEXT_DAY`로 날짜를 계산했다 |
| `TO_CHAR`, `TO_DATE`, `NVL`, `CASE`, `DECODE`를 실습했다 |
| `COUNT`, `AVG`, `SUM`, `MIN`, `MAX`와 `RANK`, `DENSE_RANK`를 실습했다 |
| `EmpDAO`에 싱글턴, `isLogin`, `empAllData`를 만들고 `UserMain`, `Login`, `EmpList` 화면을 만들었다 |

</details>

<details>
<summary><b>더 알아볼 것</b></summary>

<br>

- `chapter03_3.sql`의 `CASE`와 `DECODE`는 같은 `deptno`를 서로 다른 부서명으로 바꾼다. `deptno=30`은 `CASE`에서 `자재부`, `DECODE`에서 `기획부`이고, `deptno=40`은 `CASE`에서 `총무부`, `DECODE`에서 `비서부`, `deptno=50`은 `CASE`에서 `기획부`, `DECODE`에서 `총무부`다. `DECODE`의 기본값은 `자제부`로 적혀 있고 `CASE`의 기본값은 `신입`이다. 실행하면 박도윤(30)이 `CASE`는 `자재부`, `DECODE`는 `기획부`로 나온다.
- `chapter03_3.sql`의 `ADD_MONTHS('26/10/12',7)`처럼 날짜 문자열을 그대로 넣은 쿼리는 세션의 날짜 형식에 따라 달라질 수 있다. 이 환경에서는 2027-05-12가 나왔다. 형식이 다를 때 어떻게 되는지는 확인하지 못했다.
- `SYSDATE`를 쓴 쿼리(`NEXT_DAY(SYSDATE,'목')`, `MONTHS_BETWEEN` 등)는 실행하는 날에 따라 결과가 달라진다. README의 결과는 2026-11-30에 실행한 값이다. `NEXT_DAY`의 `'목'`은 한글 요일 설정에서 동작한 것이고 다른 언어 설정에서는 확인하지 못했다.
- `chapter03_3.sql`의 `SUBSTR(hiredate,1,2)=22`, `chapter3_2.sql`의 `SUBSTR(hiredate,1,2)=21`은 DATE 컬럼을 문자처럼 자르는 것이다. 따로 실행했을 때 `TO_CHAR(hiredate,'YY')=21`과 같은 20행이 나왔다. 날짜 형식 설정이 다르면 같은 결과가 나올지는 확인하지 못했다.
- 노트에는 `COUNT(*)`를 "NULL을 포함"이라고 적었다. `COUNT(*)`는 행 수이고 `COUNT(COMM)`이 NULL을 뺀 개수다. 실행 결과도 `COUNT(*)` 100, `COUNT(COMM)` 40이다.
- `chapter3_2.sql`의 `ORDER BY` 이중 정렬 예시(`no`, `val`)는 주석 안의 표라서 실행하지 못했다. `ORDER BY 컬럼번호`와 이중 정렬 쿼리는 1일차에 실행했다(`ORDER BY 7,2 DESC`).
- `EmpDAO.getConnection()`의 `catch(Exception ex) {}`는 아무것도 하지 않는다. 연결에 실패해도 오류가 나오지 않고 이어지는 `conn.prepareStatement`에서 `NullPointerException`이 난다. 연결 실패 상황은 실행해서 확인하지 못했다.
- `EmpDAO.empAllData()`는 `empno,ename,job,hiredate,deptno`만 읽는다. 그래서 `EmpVO`의 `comm`, `sal`은 0으로 남는다. 첫 건을 출력했을 때 `comm=0, sal=0`이었다.
- `EmpVO`의 `comm`, `sal`은 `int`인데 테이블 컬럼은 `NUMBER(10,2)`다. 소수점이 있는 값이 들어오면 어떻게 되는지는 확인하지 못했다.
- `UserMain`은 `Integer.parseInt(empno)`를 바로 호출한다. 사번 칸에 숫자가 아닌 글자를 넣으면 `NumberFormatException`이 날 것으로 코드를 읽고 판단했다. 화면은 실행하지 않아 확인하지 못했다.
- `UserMain`은 로그인할 때마다 `eList.model.addRow`로 행을 추가한다. 목록 화면에서 로그인 화면으로 돌아가는 코드는 없어서 같은 목록이 중복으로 쌓이는 경우가 있는지는 확인하지 못했다.
- `EmpList`의 `JComboBox`에 부서번호 10~80을 넣어 놨지만 `UserMain`에는 이 콤보박스에 연결된 이벤트 처리가 없다. 선택해도 목록이 바뀌지 않는다.
- `UserMain.main()`은 `com.jtattoo.plaf.hifi.HiFiLookAndFeel`을 적용한다. 클래스패스에 `JTattoo-1.6.13.jar`가 있다.
- `DeptVO`는 만들었지만 이 프로젝트에서 쓰지 않는다. `dept2` 테이블은 `chapter03_3.sql`에서 조회하지 않았다.
- `EmpDAO`에는 계정과 비밀번호가 소스에 그대로 들어 있어서 README에는 적지 않았다.

</details>

<details>
<summary><b>오늘 정리</b></summary>

<br>

- `WHERE`의 `=`는 비교이고 `UPDATE ... SET`의 `=`는 대입이다. 같지 않다는 `<>`를 권장한다.
- 비교연산자는 로그인과 상세보기, `BETWEEN`은 페이지 나누기, `IN`은 검색 필터링, `LIKE`는 `%값%` 검색에 쓴다.
- 오라클은 정렬이 안 되어 있으므로 `ORDER BY 컬럼|번호 ASC|DESC`로 정렬하고, 이중 정렬도 된다.
- 문자 함수는 `LENGTH`, `SUBSTR`, `INSTR`, `RPAD`, `REPLACE`를 자주 쓴다. 한글은 `LENGTHB`로 3바이트다.
- 숫자는 `ROUND`(반올림), `TRUNC`(버림), `CEIL`(올림), `MOD`(나머지)다. 총 페이지 수는 `CEIL(COUNT(*)/10.0)`으로 구한다.
- 날짜는 `SYSDATE`에 더하고 빼서 계산하고, `MONTHS_BETWEEN`, `ADD_MONTHS`, `LAST_DAY`, `NEXT_DAY`를 쓴다.
- `TO_CHAR`로 날짜와 숫자를 문자 형식으로 바꾸고, `NVL`로 NULL을 바꾼다. 값은 컬럼의 데이터형과 맞춰야 한다.
- `CASE`는 모든 조건을, `DECODE`는 값 하나의 비교를 처리한다.
- 집계함수는 컬럼 단위이고 단일행 함수와 같이 쓸 수 없다. 같이 쓰려면 `GROUP BY`를 쓴다.
- `COUNT(*)`는 행 수이고 `COUNT(컬럼)`은 NULL을 제외한다. `RANK`는 동점 뒤 순위를 건너뛰고 `DENSE_RANK`는 건너뛰지 않는다.
- JDBC에서 값은 `?`와 `setInt`로 넣는다. DAO는 싱글턴으로 하나만 만든다.

</details>

---

## 3일차 | 2026.11.26 (목) | 1~3장 정리 / GROUP BY / HAVING

<details>
<summary><b>1~3장 정리 (groupby_1.sql)</b></summary>

<br>

노트 앞부분에 지금까지 배운 것을 번호를 붙여 정리했다.

- 데이터베이스는 데이터를 체계적으로 저장하고 관리하는 공간이다. 윈도우의 폴더, 자바의 패키지, 오라클의 XE에 빗댔다.
- 데이터는 정형(오라클, MySQL에 저장된 데이터), 반정형(HTML, XML, JSON), 비정형(txt, pdf)으로 나눴다.
- 테이블은 행과 열로 저장하는 구조이고, 행은 객체, 열은 클래스의 멤버변수에 빗댔다. 기본키(PK)는 각 행을 구분하는 번호다.
- DBMS는 저장, 조회, 수정, 삭제, 보안, 백업, 동시성 제어를 하는 소프트웨어이고, RDBMS는 데이터를 테이블로 저장해 관계를 관리한다.
- 오라클이 SQL을 받으면 SQL 작성, 파싱(문법과 권한 확인), 실행, 결과 반환 순서로 동작한다고 적었다.
- SELECT의 실제 실행 순서는 FROM, WHERE, GROUP BY, HAVING, SELECT, ORDER BY다. 노트에는 `*`을 쓰면 입출력이 많아 느려지므로 필요한 컬럼만 쓰라고 적었다.
- 연산자별 쓰임새는 비교는 로그인, 재고 부족, 가격 조건에, `BETWEEN`은 페이징과 비등가 조인에, `IN`은 검색 필터링에, `LIKE`는 검색기에 쓴다고 적었다.
- 단일행 함수는 한 행씩 결과 하나를 돌려주고 집계 함수는 여러 행을 모아 계산한다. 함수별 쓰임새는 다음과 같다.

| 함수 | 노트에 적은 쓰임새 |
|---|---|
| LENGTH | 비밀번호 길이 검사 |
| SUBSTR | 전화번호, 우편번호 분리 |
| REPLACE | 크롤링할 때 바꿔야 하는 문자 |
| SYSDATE | 등록일, 예약일, 회원 가입 |
| MONTHS_BETWEEN | 퇴직, 근속 기간 |
| CEIL | 총 페이지 |
| TO_CHAR / TO_DATE | 댓글 날짜 변환 / 예약일 선택 |
| NVL / CASE | NULL 대체 / 별점, 다중 조건 |
| COUNT / SUM / AVG / MAX | 로그인, 장바구니, 아이디 중복 체크 / 구매 목록 / 등급 / 자동 증가 번호 |

앞으로 배울 것으로 JOIN(INNER, OUTER), 집합 연산자(`UNION`, `UNION ALL`, `INTERSECT`, `MINUS`), 서브쿼리(일반, 스칼라, 인라인뷰), DDL, DML, View, 인덱스, 시퀀스, 시노님, PL/SQL, 트리거, 정규화, 트랜잭션, 보안을 적었다.

</details>

<details>
<summary><b>GROUP BY (groupby_1.sql)</b></summary>

<br>

노트에는 GROUP BY를 같은 값을 가진 데이터끼리 그룹으로 묶어서 통계를 내는 것이라고 적었다. 쇼핑몰의 등급, 은행, 학교의 학년과 반에 쓴다고 적었다.

처음에는 부서마다 `WHERE deptno=10`부터 `WHERE deptno=80`까지 쿼리를 8번 썼다. 이것을 한 번에 하는 것이 `GROUP BY deptno`다.

```sql
SELECT COUNT(*),SUM(sal),ROUND(AVG(sal)) FROM emp WHERE deptno=10;

SELECT deptno , COUNT(*) "인원수",
       SUM(sal) "급여총합",ROUND(AVG(sal)) "부서평균"
FROM emp
GROUP BY deptno
ORDER BY deptno ASC;
```

부서별 실행 결과는 다음과 같다. 8번 쓴 쿼리의 결과와 같다.

| deptno | 인원수 | 급여총합 | 부서평균 |
|---|---|---|---|
| 10 | 13 | 64500000 | 4961538 |
| 20 | 13 | 51900000 | 3992308 |
| 30 | 13 | 64300000 | 4946154 |
| 40 | 13 | 52800000 | 4061538 |
| 50 | 12 | 62400000 | 5200000 |
| 60 | 12 | 46050000 | 3837500 |
| 70 | 12 | 62700000 | 5225000 |
| 80 | 12 | 46750000 | 3895833 |

그룹 기준을 바꿔 본 쿼리는 다음과 같다.

```sql
-- 입사년도별
SELECT TO_CHAR(hiredate,'YYYY'), COUNT(*) "인원수", SUM(sal) "급여총합",ROUND(AVG(sal)) "부서평균"
FROM emp
GROUP BY TO_CHAR(hiredate,'YYYY')
ORDER BY TO_CHAR(hiredate,'YYYY') ASC;
-- 성씨별
SELECT SUBSTR(ename,1,1),COUNT(*) FROM emp GROUP BY SUBSTR(ename,1,1);
-- 입사 요일별
SELECT TO_CHAR(hiredate,'DY'),COUNT(*) FROM emp GROUP BY TO_CHAR(hiredate,'DY');
-- 직위별
SELECT job , COUNT(*) FROM emp GROUP BY job ORDER BY job;
-- 부서별, 직위별 (이중 그룹)
SELECT deptno,job,COUNT(*) FROM emp GROUP BY deptno,job ORDER BY deptno ASC , job DESC;
```

| 그룹 기준 | 그룹 수 | 결과 |
|---|---|---|
| `hiredate` 그대로 | 100 | 사원마다 입사일이 달라 한 행씩 나온다 |
| `TO_CHAR(hiredate,'YYYY')` | 6 | 2020~2023년은 각 20명, 2024~2025년은 각 10명 |
| `SUBSTR(ename,1,1)` | 40 | 강 3명, 고 2명, 곽 2명, 구 2명, 권 3명, 김 3명 등 |
| `TO_CHAR(hiredate,'DY')` | 7 | 금 16, 목 14, 수 14, 월 13, 일 13, 토 13, 화 17 |
| `job` | 6 | 과장 20, 대리 20, 부장 10, 사원 30, 차장 10, 팀장 10 |
| `deptno, job` | 28 | 부서 10은 차장 3, 사원 3, 부장 2, 과장 5 |

입사 연도별 급여는 다음과 같다.

| 연도 | 인원수 | 급여총합 | 평균 |
|---|---|---|---|
| 2020 | 20 | 84900000 | 4245000 |
| 2021 | 20 | 88300000 | 4415000 |
| 2022 | 20 | 91100000 | 4555000 |
| 2023 | 20 | 94100000 | 4705000 |
| 2024 | 10 | 45450000 | 4545000 |
| 2025 | 10 | 47550000 | 4755000 |

직위별 평균 급여는 부장 6790000, 팀장 6300000, 차장 5710000, 과장 4940000, 대리 3630000, 사원 3066667이다.

`WHERE`는 그룹을 만들기 전에 행을 거른다. 부서별로 성과급을 받는 사원 수를 구하는 쿼리에는 번호를 붙여서 실행 순서를 적었다(`FROM` 1, `WHERE` 2, `GROUP BY` 3, `SELECT` 4, `ORDER BY` 5).

```sql
SELECT deptno,COUNT(*),SUM(sal) --4
FROM emp  -- 1
WHERE comm IS NOT NULL -- 2
GROUP BY deptno  --3
ORDER BY deptno; --5
```

결과는 부서 10이 5명, 20이 6명, 30이 4명, 40이 6명, 50이 5명, 60이 4명, 70이 6명, 80이 4명이다.

</details>

<details>
<summary><b>HAVING과 WHERE의 차이 (groupby_1.sql, groupby_having.sql)</b></summary>

<br>

노트에는 `WHERE`는 그룹을 만들기 전에 데이터 행을 걸러내고, `HAVING`은 그룹으로 묶은 통계 결과를 걸러낸다고 적었다. `HAVING`은 `GROUP BY`가 있을 때만 쓸 수 있고 집계 함수를 쓸 수 있다.

```sql
SELECT deptno,COUNT(*),ROUND(AVG(sal))
FROM emp
GROUP BY deptno
HAVING ROUND(AVG(sal))>4061538;
```

결과는 부서 10(4961538), 30(4946154), 50(5200000), 70(5225000) 4행이다. 노트에는 실행 순서를 줄마다 풀어 적었다. `FROM emp`로 emp를 가져오고, `GROUP BY deptno`로 부서별로 묶고, `HAVING`으로 평균이 큰 그룹을 고르고, `SELECT`로 부서번호, 인원수, 평균을 출력한다.

`groupby_having.sql`은 파일 전체가 `/* */` 주석이고 GROUP BY 문제 20개와 HAVING 문제 20개가 들어 있다. 주석 안의 쿼리라서 하나씩 따로 실행해서 확인했다. 노트에는 `COUNT`, `SUM`, `AVG`는 NULL을 제외한다고도 적었다.

GROUP BY 문제 20개는 다음과 같은 쿼리로 풀었다.

```sql
-- 4. 부서별 최고 급여
SELECT deptno,MAX(sal) "최고 급여" FROM emp GROUP BY deptno;
-- 10. 입사 연도별 사원 수
SELECT EXTRACT(year FROM hiredate) as hire_date, COUNT(*) "인원수"
FROM emp
GROUP BY EXTRACT(year FROM hiredate)
ORDER BY 1;
-- 13. 부서별 커미션 지급 대상자 수
SELECT deptno,COUNT(comm) as comm FROM emp GROUP BY deptno;
SELECT deptno,COUNT(*) as comm FROM emp WHERE comm IS NOT NULL GROUP BY deptno;
-- 15. 급여와 커미션을 합산한 평균 보수 (NULL은 0)
SELECT deptno, ROUND(AVG(sal+NVL(comm,0))) as avg FROM emp GROUP BY deptno ORDER BY deptno;
-- 19. 입사 연도별, 직급별 사원 수
SELECT EXTRACT(year from hiredate) "hire_date",job, COUNT(*) "사원수"
FROM emp
GROUP BY EXTRACT(year from hiredate), job
ORDER BY "hire_date";
```

| 문제 | 결과 |
|---|---|
| 1 부서별 사원 수 | 10, 20, 30, 40은 13명, 50, 60, 70, 80은 12명 |
| 2 부서별 급여 합계 | 부서 10이 ￦64,500,000 등 8행 |
| 4, 5 부서별 최고, 최저 급여 | 최고는 부서 30과 70이 7000000, 최저는 부서 10이 2800000 |
| 7 직급별 평균 급여 | 사원 3066667, 대리 3630000 등 6행 |
| 10 입사 연도별 사원 수 | 2020~2023년 20명씩, 2024~2025년 10명씩 |
| 12 입사 월별 사원 수 | 1월부터 10월까지 각 10명 |
| 13 부서별 커미션 대상자 수 | 두 쿼리 모두 부서 10이 5, 20이 6, 30이 4, 40이 6, 50이 5, 60이 4, 70이 6, 80이 4 |
| 14 부서별 커미션 평균 | 부서 10이 380000, 20이 275000, 30이 425000 등 |
| 15 급여와 커미션을 합산한 평균 | 부서 10이 5107692, 20이 4119231 등 |
| 19 입사 연도별, 직급별 사원 수 | 36행. 2020년은 과장 4, 대리 4, 부장 2, 사원 6, 차장 2, 팀장 2 |
| 20 부서별 급여 총액, 사원 수, 평균 | 부서 10이 64500000, 13명, 4961538 등 8행 |

HAVING 문제 20개의 실행 결과는 다음과 같다.

| 문제 | 조건 | 결과 |
|---|---|---|
| 1 | 사원 10명 이상 부서 | 8개 부서 모두 (13명 4개, 12명 4개) |
| 2 | 평균 급여 400만원 이상 부서 | 부서 10, 30, 40, 50, 70 (5행) |
| 3 | 급여 총액이 `>3000000` | 8개 부서 모두 |
| 4 | 최고 급여 `>=6000000` | 8개 부서 모두 |
| 5 | 최저 급여 `>=3000000` | 부서 20, 50, 70 |
| 6 | 사원 수 5명 이상 직급 | 6개 직급 모두 |
| 7 | 직급 평균 급여 `>=4500000` | 과장, 부장, 차장, 팀장 |
| 8 | 직급 급여 합계 `>=90000000` | 사원 92000000, 과장 98800000 |
| 9 | `COUNT(comm)>=3` 부서 | 8개 부서 모두 |
| 10 | 부서 커미션 평균 `>=300000` | 부서 10, 30, 40, 50, 60, 70, 80 (7행) |
| 11 | 10명 이상이고 평균 400만원 이상 | 부서 10, 30, 40, 50, 70 |
| 12 | 최고와 최저 차이 `>=3000000` | 8개 부서 모두. 부서 10은 4100000 |
| 13 | 직급 평균이 전체 평균보다 높다 | 과장, 부장, 차장, 팀장 |
| 14 | 입사 연도별 15명 이상 | 2020~2023년 (각 20명) |
| 15 | 입사 월별 5명 이상 | 1월~10월 (각 10명) |
| 16 | 부서 급여 총액 `>=50000000` | 부서 10, 20, 30, 40, 50, 70 |
| 17 | 부서 평균 급여가 350만~500만 | 부서 10, 20, 30, 40, 60, 80 |
| 18 | 커미션 대상자 있고 5명 이상 | 8개 부서 모두 |
| 19 | 부서, 직급별 2명 이상 | 28행 |
| 20 | 10명 이상이고 최고 급여 `>=6000000` | 8개 부서 모두 |

13번은 전체 평균을 먼저 `SELECT ROUND(AVG(sal)) FROM emp;`로 구하고(4514000) 그 값을 `HAVING AVG(sal)>4514000`에 직접 적었다.

9번에는 `COUNT(*)`와 `COUNT(comm)`의 차이를 확인하는 쿼리가 있다. 실행 결과 `COUNT(*)`는 100, `COUNT(comm)`은 40, `WHERE comm IS NULL`은 60이다.

별칭에 대해서는 노트에 이렇게 적었다. `AS 별칭`이나 `"별칭"`은 `SELECT` 뒤에서 쓸 수 있고, `WHERE`와 `GROUP BY`에서는 쓸 수 없고 `ORDER BY`에서는 쓸 수 있다. 따로 실행해서 확인했다. `GROUP BY "hire_date"`와 `WHERE hire_date=2020`은 `ORA-00904: 부적합한 식별자`가 나고 `ORDER BY hire_date`는 된다.

`EXTRACT(year FROM hiredate)`는 연도를 숫자로 가져온다. 노트에는 `TO_CHAR`는 문자로 바꾸고, `EXTRACT`는 실무에서 쓰는 숫자 추출이라고 적었다. 쓰임새는 연도별 매출, 월별 주문 건수, 입사자 수 같은 관리자 페이지의 통계다.

노트에 적은 주의점은 다음과 같다(159~161쪽).

- `GROUP BY`가 있으면 `SELECT`에는 그룹 기준 컬럼과 집계 함수만 쓸 수 있다.
- `GROUP BY`가 없는 쿼리에서 컬럼과 집계 함수를 같이 쓸 수 없다.

따로 실행해서 확인했다. `SELECT deptno,ename,COUNT(*) FROM emp GROUP BY deptno`는 `ORA-00979: GROUP BY 표현식이 아닙니다`, `WHERE COUNT(*)>10`은 `ORA-00934: 그룹 함수는 허가되지 않습니다`가 난다.

</details>

<details>
<summary><b>페이지 나누기와 검색 (OracleProject_3)</b></summary>

<br>

`com.sist.emp`에 `EmpVO`, `EmpDAO`, `UserMain`을 만들었다. `UserMain` 맨 위 주석에는 내장 함수 정리(209~221쪽), GROUP BY(157~162쪽), HAVING을 다음 시간에 하고, 그다음 JOIN(INNER, OUTER)을 한다고 적었다.

`EmpVO` 주석에는 오라클과 자바 데이터형의 짝을 적었다. `NUMBER`는 정수면 `int`, 실수면 `double`이고 `CHAR`, `VARCHAR2`, `CLOB`은 `String`, `DATE`, `TIMESTAMP`는 `java.util.Date`다.

`EmpDAO`는 싱글턴이다. DAO는 테이블당 한 개씩 만들어 재사용한다고 적었다. 기능은 세 개다.

```java
// 페이지 나누기 : page는 1부터
String sql="SELECT empno,ename,job,hiredate,sal "
          +"FROM emp "
          +"ORDER BY empno ASC "
          +"OFFSET ? ROWS FETCH NEXT 10 ROWS ONLY";
int start=(page*10)-10;
ps.setInt(1, start);

// 총 페이지
String sql="SELECT CEIL(COUNT(*)/10.0) FROM emp";

// 이름 검색
String sql="SELECT empno,ename,job,hiredate,sal "
          +"FROM emp "
          +"WHERE ename LIKE '%'||?||'%'";
```

노트에는 MySQL에서는 `LIMIT 0,10`이라고 적었고, 10개씩 보여 줄 때 페이지 1은 0번부터 9번, 페이지 2는 10번부터 19번이다.

`EmpDAO`를 직접 호출해서 확인한 결과는 다음과 같다. `UserMain`의 메뉴 입력(`Scanner`)은 실행하지 않았다.

| 호출 | 결과 |
|---|---|
| `empTotalPage()` | 10 |
| `empListData(1)` | 10건. 1001 김민준부터 1010까지 |
| `empListData(10)` | 10건. 1091 한예지부터 1100까지 |
| `empListData(11)` | 0건 |
| `empFindData("채")` | 5건. 첫 건 윤채원 |
| `empFindData("")` | 100건 |

</details>

<details>
<summary><b>실습</b></summary>

<br>

| 한 일 |
|---|
| `groupby_1.sql`에 1~3장 내용을 번호를 붙여 노트로 정리했다 |
| 부서별 쿼리 8개를 `GROUP BY deptno` 하나로 줄였다 |
| 입사 연도, 성씨, 입사 요일, 직위, 부서와 직위(이중 그룹)로 그룹을 묶어 인원수, 합계, 평균을 구했다 |
| `HAVING`으로 평균 급여가 4061538보다 큰 부서를 골랐다 |
| `groupby_having.sql`에 GROUP BY 문제 20개와 HAVING 문제 20개를 풀었다 |
| `EXTRACT(year FROM hiredate)`로 입사 연도별, 입사 월별 사원 수를 구했다 |
| `OracleProject_3`의 `EmpDAO`에 `OFFSET ? ROWS FETCH NEXT 10 ROWS ONLY`로 페이지 나누기, `LIKE '%'\|\|?\|\|'%'`로 이름 검색을 만들었다 |

</details>

<details>
<summary><b>더 알아볼 것</b></summary>

<br>

- `groupby_having.sql`의 HAVING 3번 제목은 "급여 총액이 3000만원 이상"인데 쿼리는 `HAVING SUM(sal)>3000000`이다. 3000000은 300만이고 `>=`도 아니다. 실행하면 8개 부서가 모두 나온다.
- 같은 파일 8번 제목은 "급여 합계가 1억원 이상인 직급"인데 쿼리는 `HAVING SUM(sal)>=90000000`이다. 이 쿼리는 사원, 과장 2행이 나온다. 따로 `>=100000000`으로 실행하니 부서별, 직급별 모두 0행이었다.
- 같은 파일 2번 주석에는 "GROUP BY가 없는 경우에는 HAVING은 사용이 불가능"이라고 적혀 있다. 따로 실행하니 `SELECT COUNT(*) FROM emp HAVING COUNT(*)>=10`은 오류 없이 100이 나왔고, `SELECT deptno FROM emp HAVING COUNT(*)>=10`은 `ORA-00937: 단일 그룹의 그룹 함수가 아닙니다`가 났다. 집계 함수만 쓰면 `GROUP BY` 없이도 `HAVING`이 된다.
- HAVING 문제 중 1, 3, 4, 6, 9, 12, 18, 20번과 15번은 조건에 걸러지는 그룹이 없어서 모든 그룹이 나왔다. 15번은 1~10월 각 10명이라 10행이 모두 나오고 11월, 12월 입사자는 없다.
- `groupby_1.sql`의 "부서별로 성과급을 받는 사원수, 총 성과급" 쿼리는 `SUM(sal)`을 쓰고 있어서 성과급(`comm`)의 합이 아니라 그 사원들의 급여 합이다. 결과는 부서 10이 28800000이다.
- `groupby_1.sql`의 입사년도별과 입사 요일별 쿼리에서 평균 컬럼 별칭이 "부서평균"이다.
- `groupby_1.sql`의 `HAVING ROUND(AVG(sal))>4061538`, `groupby_having.sql`의 13번 `HAVING AVG(sal)>4514000`은 먼저 구한 값을 직접 적었다. 서브쿼리로 합치는 방법은 5일차에 나온다.
- `EmpDAO.empListData(page)`에 `page`가 0이나 음수일 때 어떻게 되는지는 실행하지 못했다. `start`가 음수가 되고 `OFFSET`에 음수를 넣으면 오류가 날 것으로 코드를 읽고 판단했다.
- `EmpDAO.empFindData("")`는 100건 모두 나온다. 빈 문자열일 때 막는 코드는 없다.
- `UserMain`은 `scan.nextInt()`로 메뉴를 읽는다. 숫자가 아닌 입력을 넣으면 `InputMismatchException`이 날 것으로 코드를 읽고 판단했다. 실행하지 않았다.
- `EmpVO`의 `comm`, `sal`은 `int`인데 컬럼은 `NUMBER(10,2)`다. `EmpDAO`에도 `getConnection()`의 `catch(Exception ex) {}`가 비어 있다.
- `EmpDAO`에 계정과 비밀번호가 소스에 그대로 들어 있다.

</details>

<details>
<summary><b>오늘 정리</b></summary>

<br>

- 데이터베이스, 테이블, 행(객체), 열(멤버변수), 기본키를 자바에 빗대 정리했다.
- `GROUP BY`는 같은 값끼리 묶어 통계를 내고, `SELECT`에는 그룹 기준 컬럼과 집계 함수만 쓸 수 있다.
- `WHERE`는 그룹을 만들기 전에 행을 거르고, `HAVING`은 그룹의 통계 결과를 거른다. `WHERE`에는 집계 함수를 쓸 수 없다.
- 별칭은 `ORDER BY`에서만 쓸 수 있고 `WHERE`, `GROUP BY`에서는 쓸 수 없다.
- `COUNT(*)`는 행 수, `COUNT(컬럼)`은 NULL을 뺀 개수이고 `SUM`, `AVG`도 NULL을 제외한다.
- 연도, 월은 `EXTRACT(year FROM hiredate)`로 숫자로 가져와 그룹으로 묶는다.
- 페이지 나누기는 `OFFSET ? ROWS FETCH NEXT 10 ROWS ONLY`와 `CEIL(COUNT(*)/10.0)`으로 한다. 이름 검색은 `LIKE '%'||?||'%'`다.

</details>

---

## 4일차 | 2026.11.27 (금) | 도서 테이블 검색 / JOIN / OUTER JOIN / 집합 연산자

<details>
<summary><b>도서 테이블 구조와 관계 (chapter03_4.sql)</b></summary>

<br>

`chapter03_4.sql`은 파일 전체가 `/* */` 주석이고 교재 145~169쪽의 예제를 정리한 노트다. 안에 있는 쿼리는 하나씩 따로 실행해서 확인했다.

노트에 적은 테이블 구조와 관계는 다음과 같다.

| 테이블 | 컬럼 |
|---|---|
| BOOK(도서) | bookid(PK), bookname, publisher, price |
| CUSTOMER(고객) | custid(PK), name, address, phone |
| ORDERS(주문) | orderid(PK), custid, bookid, saleprice, orderdate |

고객 1명이 주문을 여러 개 하고(1:n), 도서 1권도 주문 여러 개에 들어간다(1:n). 노트에는 `ORDERS`를 두 테이블을 연결하는 매핑 테이블이라고 적었다.

</details>

<details>
<summary><b>도서 검색 쿼리 (chapter03_4.sql)</b></summary>

<br>

노트에는 SELECT에서 `*`을 쓰면 입출력이 반복되어 느려지므로 튜닝할 때 쓰지 않는다고 적었다. 컬럼은 `,`로 구분하고 키워드가 나오면 한 칸을 띄운다고 적었다.

```sql
-- [3-3] 중복 없는 출판사
SELECT DISTINCT publisher FROM book;
-- [3-4] 가격이 20000 미만
SELECT * FROM book WHERE price<20000;
-- [3-5] 가격이 10000 ~ 20000
SELECT * FROM book WHERE price BETWEEN 10000 AND 20000;
SELECT * FROM book WHERE price>=10000 AND price<=20000;
-- [3-6] 출판사가 굿스포츠, 대한미디어
SELECT * FROM book WHERE publisher IN('굿스포츠','대한미디어');
SELECT * FROM book WHERE publisher='굿스포츠' OR publisher='대한미디어';
-- [3-7] 축구의 역사를 출간한 출판사
SELECT publisher FROM book WHERE bookname='축구의 역사';
-- [3-8] 축구가 포함된 도서
SELECT bookname,publisher FROM book WHERE bookname LIKE '%축구%';
-- [3-9] 두 번째 글자가 구
SELECT * FROM book WHERE bookname LIKE '_구%';
-- [3-10] 축구 도서 중 20000 이상
SELECT * FROM book WHERE bookname LIKE '%축구%' AND price>=20000;
-- [3-12] 이름순 (내림차순)
SELECT * FROM book ORDER BY bookname DESC;
-- [3-13] 가격순, 같으면 이름순
SELECT * FROM book ORDER BY price ASC,bookname ASC;
```

`book`은 110행이다. 실행 결과는 다음과 같다.

| 쿼리 | 결과 |
|---|---|
| `DISTINCT publisher` | 13행. 굿스포츠, 나무수, 대한미디어, 이상미디어 등 |
| `price<20000` | 29행 |
| `BETWEEN 10000 AND 20000`, `>=10000 AND <=20000` | 각각 29행 |
| `IN('굿스포츠','대한미디어')`, `OR` | 각각 24행 |
| `bookname='축구의 역사'`의 출판사 | 굿스포츠 |
| `LIKE '%축구%'` | 7행 |
| `LIKE '_구%'` | 11행. 축구의 역사, 축구아는 여자, 야구의 추억 등 |
| `%축구%` 이고 `price>=20000` | 2행. 축구의 이해(22000), 한국 축구의 역사(22000) |
| `ORDER BY bookname DESC`의 첫 행 | 회계학 기초(한빛미디어) |
| `ORDER BY price ASC,bookname ASC`의 첫 행 | 역도 단계별기술(6000) |

노트에 적은 연산자 쓰임새는 `AND`는 JOIN에서 주로, `OR`는 `LIKE`처럼 여러 개를 동시에 검색할 때, `BETWEEN`은 페이징과 비등가 조인에 쓴다는 것이다. `=`는 오라클은 `=`, 자바는 `==`, 자바스크립트는 `===`라고 적었다. 문장을 `;`으로 끝내는 것은 자바에서는 자동으로 된다. 노트에는 인덱스는 속도가 빠르지만 수정, 삭제, 추가가 많으면 다시 만들어야 한다고도 적었다.

</details>

<details>
<summary><b>주문 집계와 GROUP BY (chapter03_4.sql)</b></summary>

<br>

집계 함수는 여러 행을 묶어 컬럼 단위로 계산한다. 주문 테이블(`orders`)은 210행이다.

```sql
-- [3-15] 총판매액
SELECT TO_CHAR(SUM(saleprice),'L999,999,999') FROM orders;
-- [3-16] 고객별 총판매액
SELECT custid,SUM(saleprice) FROM orders GROUP BY custid;
-- [3-17] 합계, 평균, 최저, 최고
SELECT SUM(saleprice), AVG(saleprice), MIN(saleprice), MAX(saleprice) FROM orders;
-- [3-18] 판매 건수
SELECT COUNT(*) from ORDERS;
-- [3-19] 고객별 총 수량, 총 판매액
SELECT custid, COUNT(*), SUM(saleprice) FROM orders GROUP BY custid;
-- [3-20] 8000 이상 구매 중 2권 이상 구매한 고객별 수량
SELECT custid, COUNT(*) FROM orders
WHERE saleprice>=8000
GROUP BY custid
HAVING count(*) > =2;
```

| 쿼리 | 결과 |
|---|---|
| 총판매액 | ￦4,913,000 |
| 합계, 평균, 최저, 최고 | 4913000, 약 23395.24, 5500, 38000 |
| 판매 건수 | 210 |
| 고객별 (`GROUP BY custid`) | 105행. 고객 1은 4건 51000, 고객 2는 3건 35000, 고객 3은 4건 64000, 고객 4는 3건 40500 |
| [3-20] | 97행. 고객 1은 3건, 고객 2는 2건, 고객 3은 3건, 고객 4는 2건 |

[3-20]은 노트에 실행 순서도 적었다. `FROM orders`로 읽고, `WHERE saleprice>=8000`으로 8000 이상만 남기고, `GROUP BY custid`로 고객별로 묶고, `HAVING COUNT(*)>=2`로 2건 이상인 고객만 남기고, `SELECT`로 출력한다. 노트에는 `WHERE`는 그룹 전에 걸러내고 `HAVING`은 그룹 결과를 거른다고 적었다.

</details>

<details>
<summary><b>JOIN 개념과 INNER JOIN (chapter03_4.sql, inner-join.sql)</b></summary>

<br>

노트에는 JOIN의 목적을 이렇게 적었다. 테이블에 중복된 데이터가 많으면 나눠서 저장하고(3정규화), 나뉜 데이터를 공통 컬럼으로 연결해서 한 번에 조회한다. 영화와 회원 테이블 사이에 예약 테이블을 따로 두는 것이 예다. 컬럼 이름은 달라도 저장된 값이 같으면 된다.

사용하는 이유는 세 가지다.

- 중복 데이터를 줄인다.
- 여러 테이블의 정보를 한 번에 검색한다.
- 관련된 데이터를 통합한다.

종류는 다음과 같이 적었다.

- INNER JOIN은 같은 값이 있을 때만 나온다. 등가 조인(`=`)과 비등가 조인(비교 연산자, `BETWEEN`)이 있다.
- OUTER JOIN은 INNER JOIN에 NULL 처리를 더한 것이다. `LEFT OUTER JOIN`, `RIGHT OUTER JOIN`이 있다.
- 컬럼 이름이 같을 때 `NATURAL JOIN`, `JOIN ~ USING`을 쓴다.

오라클 조인과 ANSI 조인은 이렇게 쓴다. 노트에는 ANSI 조인이 모든 데이터베이스에서 쓸 수 있어서 권장이라고 적었다.

```sql
-- 오라클 조인
SELECT empno,ename,job,hiredate,sal,dname,loc FROM emp , dept WHERE emp.deptno=dept.deptno;
SELECT empno,ename,job,hiredate,sal,dname,loc FROM emp e , dept d WHERE e.deptno=d.deptno;
-- ANSI 조인 (INNER 생략)
SELECT empno,ename,job,hiredate,sal,dname,loc FROM emp JOIN dept ON emp.deptno=dept.deptno;
SELECT empno,ename,job,hiredate,sal,dname,loc FROM emp e JOIN dept d ON e.deptno=d.deptno;
-- 자연 조인, USING
SELECT empno,ename,job,hiredate,sal,dname,loc FROM emp NATURAL JOIN dept;
SELECT empno,ename,job,hiredate,sal,dname,loc FROM emp JOIN dept USING(deptno);
```

노트에는 컬럼 이름이 두 테이블에 같으면 `테이블명.컬럼`이나 `별칭.컬럼`으로 구분해야 하고, 안 하면 "애매한 정의" 오류가 난다고 적었다. 자연 조인은 극히 드물게 쓴다고도 적었다.

`DESC dept`로 구조를 확인했다. `emp.deptno`는 FK이고 `dept.deptno`는 PK다. `dept`는 9행이다.

| deptno | dname | loc |
|---|---|---|
| 10 | 인사부 | 서울 |
| 20 | 총무부 | 부산 |
| 30 | 영업부 | 대구 |
| 40 | 회계부 | 인천 |
| 50 | 개발부 | 대전 |
| 60 | 마케팅부 | 광주 |
| 70 | 기획부 | 울산 |
| 80 | 생산부 | 수원 |
| 90 | 관리부 | 제주 |

위 6개 조인 쿼리는 모두 100행이다. 첫 행은 1001 김민준, 사원, 2020-01-10, 2800000, 인사부, 서울이다. `chapter03_4.sql`의 도서 주문 3중 조인도 확인했다.

```sql
SELECT orderid,name,bookname,saleprice,orderdate
FROM orders JOIN customer
ON orders.custid=customer.custid
JOIN book
ON orders.bookid=book.bookid;
```

결과는 210행이다. 첫 행은 주문 1, 박지성, 축구의 역사, 6000, 2020-07-01이다.

</details>

<details>
<summary><b>비등가 조인과 조건 추가 (inner-join.sql)</b></summary>

<br>

급여 등급 테이블 `salgrade`는 파일 맨 위에 `CREATE TABLE`과 `INSERT`가 주석으로 들어 있다. 현재 `salgrade`는 5행이다.

| grade | losal | hisal |
|---|---|---|
| 1 | 700000 | 1200000 |
| 2 | 1200001 | 2500000 |
| 3 | 2500001 | 4000000 |
| 4 | 4000001 | 6000000 |
| 5 | 6000001 | 10000000 |

급여가 `losal`~`hisal` 범위에 들어가는 등급을 연결하는 것이 비등가 조인이다. 노트에는 조인을 자바의 이중 `for`문에 빗대어 적었다. `emp`의 행마다 `dept`를 돌면서 같은 값이면 출력한다.

```sql
-- 비등가 조인
SELECT empno,ename,job,hiredate,sal,grade
FROM emp JOIN salgrade
ON sal BETWEEN losal AND hisal;
-- 2중 조인 (emp, dept, salgrade)
SELECT empno,ename,job,hiredate,sal,dname,loc,grade
FROM emp JOIN dept
ON emp.deptno=dept.deptno
JOIN salgrade
ON sal BETWEEN losal AND hisal;
```

두 쿼리 모두 오라클 조인(`WHERE`)으로 쓴 쿼리와 같이 100행이다. 급여 2800000인 김민준은 등급 3, 급여 7000000인 권나은은 등급 5다.

조인 조건 뒤에 다른 조건을 `AND`로 붙이는 쿼리는 다음과 같다. 노트에는 조인 조건과 다른 조건을 같이 `AND`로 쓴다고 적었다.

| 쿼리의 조건 | 결과 |
|---|---|
| `ename='안수빈'` | 1행. 1057 안수빈, 과장, 인사부, 서울 |
| `job='과장'` | 20행 |
| `emp.*,dname,loc`로 emp 전체 컬럼 | 9개 컬럼, 100행 |
| `ename LIKE '김%'`, 이름 + 근무지 + 부서명 | 3행. 김민준, 김서윤, 김하윤 (인사부, 서울) |
| `loc<>'서울'` | 87행 |
| `loc='수원' AND ename LIKE '황%'` | 3행. 황시윤, 황나윤, 황수현 (생산부) |
| `loc IN('서울','부산')` | 26행 |
| `comm IS NOT NULL` | 40행 |
| `TO_CHAR(hiredate,'DAY')='금요일'` + 부서 + 급여 등급 | 16행 |

부서별 집계를 조인과 함께 쓴 쿼리는 다음과 같다. 노트에는 집계 함수는 `GROUP BY` 없이 컬럼과 같이 쓸 수 없다고 적었다.

```sql
SELECT dname,COUNT(*) FROM emp JOIN dept ON emp.deptno=dept.deptno GROUP BY dname;
SELECT dname,ROUND(AVG(sal)) FROM emp JOIN dept ON emp.deptno=dept.deptno GROUP BY dname;
SELECT dname,job,COUNT(*) FROM emp JOIN dept ON emp.deptno=dept.deptno GROUP BY dname,job;
```

부서별 인원수는 인사부, 총무부, 영업부, 회계부가 13명이고 그 아래 부서는 12명이다(8행). 평균 급여는 인사부 4961538, 총무부 3992308, 영업부 4946154, 회계부 4061538 등이다. 부서와 직급별은 28행이다.

노트에는 요일 형식 `DY`는 "월", `DAY`는 "월요일"이라고 적었고 `EXTRACT(year FROM hiredate)`로 연도, 월, 일, 시, 분, 초를 가져온다고 적었다. 파일 맨 아래에 `select MAX(empno) FROM emp;`가 있고 결과는 1100이다.

</details>

<details>
<summary><b>OUTER JOIN (outer-join.sql, inner-join.sql)</b></summary>

<br>

노트에는 OUTER JOIN을 조건이 일치하지 않는 데이터도 조회하는 조인이라고 적었다. 관리자 페이지에 쓴다고 적었고, INNER JOIN은 조건이 맞는 것만 나오고 NULL이 있으면 추출할 수 없다고 적었다. 종류와 관계는 다음과 같다.

- `LEFT OUTER JOIN`은 INTERSECT와 MINUS(emp-dept)를 합친 것이라고 적었다.
- `RIGHT OUTER JOIN`은 INTERSECT와 MINUS(dept-emp)를 합친 것이다.
- `FULL OUTER JOIN`은 INTERSECT와 UNION이다. ANSI에만 있다.

오라클 조인은 부족한 쪽에 `(+)`를 붙인다.

```sql
-- 모든 부서와 사원 이름 (LEFT / RIGHT)
SELECT dept.deptno,dname,ename FROM dept LEFT OUTER JOIN emp ON dept.deptno=emp.deptno;
SELECT dept.deptno,dname,ename FROM emp RIGHT OUTER JOIN dept ON emp.deptno=dept.deptno;
-- 부서별 평균 급여 (사원이 없는 부서도)
SELECT dname,ROUND(AVG(sal)) "평균 급여" FROM dept LEFT OUTER JOIN emp ON dept.deptno=emp.deptno GROUP BY dname;
SELECT dname,ROUND(AVG(sal)) "평균 급여" FROM dept,emp WHERE dept.deptno=emp.deptno(+) GROUP BY dname;
-- 사원이 없는 부서의 갯수
SELECT COUNT(*) "부서수" FROM dept LEFT OUTER JOIN emp ON dept.deptno=emp.deptno WHERE empno IS NULL;
```

| 쿼리 | 결과 |
|---|---|
| `LEFT OUTER JOIN`, `RIGHT OUTER JOIN`으로 부서와 사원 이름 | 각각 101행. 100명 + 사원이 없는 부서 1행 |
| 부서별 평균 급여 (`LEFT`, `(+)`, `RIGHT`, `(+)` 4가지) | 모두 9행. 인사부 4961538, 총무부 3992308 등 |
| 사원이 없는 부서 수 | 1 |

`dept`가 9행이고 `emp`에 부서번호 90이 없어서 `관리부`(90)가 사원 이름이 NULL로 나온다. 노트에는 "90 => 사원 이름이 없다 (null)"이라고 적었다. 부서별 평균 급여에서 관리부의 평균은 NULL이다.

노트에는 `emp`와 `dept` 중 어느 쪽을 기준으로 쓰는지에 따라 왼쪽 오른쪽이 정해진다고 적었다. `emp`가 왼쪽이고 `dept`가 오른쪽이면 `RIGHT`, `dept`가 왼쪽이고 `emp`가 오른쪽이면 `LEFT`다. `inner-join.sql` 맨 아래에도 `emp RIGHT OUTER JOIN dept` 쿼리가 있고 101행이다.

</details>

<details>
<summary><b>집합 연산자 (outer-join.sql)</b></summary>

<br>

`aaa`, `bbb` 테이블에 숫자를 넣고 집합 연산을 해 봤다. `aaa`는 1~5, `bbb`는 4~8이다.

```sql
CREATE TABLE aaa(no NUMBER);
CREATE TABLE bbb(no NUMBER);
INSERT INTO aaa VALUES(1);  -- 1~5
INSERT INTO bbb VALUES(4);  -- 4~8

SELECT no FROM aaa UNION SELECT no FROM bbb;
SELECT no FROM aaa UNION ALL SELECT no FROM bbb;
SELECT no FROM aaa INTERSECT SELECT no FROM bbb;
SELECT no FROM bbb MINUS SELECT no FROM aaa;
```

| 쿼리 | 결과 |
|---|---|
| `UNION` | 1~8 (8행) |
| `UNION ALL` | 10행. 4와 5가 두 번씩 나온다 |
| `INTERSECT` | 4, 5 |
| `bbb MINUS aaa` | 6, 7, 8 |

`UNION`은 중복을 없애고 `UNION ALL`은 중복을 그대로 둔다. `CREATE TABLE`과 `INSERT`는 DB를 바꾸는 문장이라 다시 실행하지 않았다. 현재 `aaa`, `bbb` 테이블은 이미 5행씩 들어 있어서 위 결과는 그 상태에서 `SELECT`만 실행한 것이다.

</details>

<details>
<summary><b>조인 결과를 자바로 받기 (OracleProject_4)</b></summary>

<br>

`EmpVO`가 `DeptVO`를 멤버로 가진다. 노트에는 "포함 클래스 => 조인"이라고 적었다.

```java
@Getter
@Setter
public class EmpVO {
  private int empno,deptno,sal,comm;
  private String ename,job;
  private Date hiredate;
  private DeptVO dvo=new DeptVO(); // 포함 클래스 => 조인
}
```

`EmpDAO.empdeptJoinData()`는 조인 쿼리로 부서명과 근무지를 한 번에 가져와서 `vo.getDvo().setDname(...)`, `vo.getDvo().setLoc(...)`에 넣는다.

```java
String sql="SELECT empno,ename,job,hiredate,sal,dname,loc "
          +"FROM emp JOIN dept "
          +"ON emp.deptno=dept.deptno "
          +"ORDER BY empno ASC";
```

`UserMain`을 직접 실행해서 확인했다. 100줄이 출력됐고 첫 줄은 `1001 김민준 사원 2020-01-10 2800000 인사부 서울`, 마지막 줄은 `1100 홍다솜 팀장 2025-10-28 6600000 회계부 인천`이다.

</details>

<details>
<summary><b>실습</b></summary>

<br>

| 한 일 |
|---|
| `chapter03_4.sql`에 book, customer, orders 구조와 관계를 정리하고 [3-1]~[3-20] 쿼리를 적었다 |
| `book`을 `DISTINCT`, `BETWEEN`, `IN`, `LIKE`, `ORDER BY`로 검색했다 |
| `orders`에서 총판매액, 고객별 판매액, 8000 이상 2건 이상 구매 고객을 구했다 |
| `inner-join.sql`에서 `emp`와 `dept`를 오라클 조인, ANSI 조인, `NATURAL JOIN`, `JOIN ~ USING`으로 연결했다 |
| `salgrade`로 비등가 조인과 `emp`, `dept`, `salgrade` 3중 조인을 했다 |
| 조인에 `AND` 조건, `GROUP BY`, `IN`을 붙여 부서명별 인원수, 평균 급여, 부서와 직급별 인원수를 구했다 |
| `outer-join.sql`에서 `LEFT`, `RIGHT OUTER JOIN`과 `(+)`로 사원이 없는 부서(관리부)를 확인했다 |
| `aaa`, `bbb` 테이블로 `UNION`, `UNION ALL`, `INTERSECT`, `MINUS`를 실습했다 |
| `OracleProject_4`의 `EmpVO`에 `DeptVO`를 넣고 `EmpDAO.empdeptJoinData()`로 조인 결과를 받아 출력했다 |

</details>

<details>
<summary><b>더 알아볼 것</b></summary>

<br>

- `chapter03_4.sql`의 [3-16] 제목은 "김연아 고객이 주문한 도서의 총판매액"인데 쿼리는 `SELECT custid,SUM(saleprice) FROM orders GROUP BY custid`라서 고객 전체 105행이 나온다. 김연아는 고객번호 2이고 총판매액은 35000이다. 이 값은 따로 쿼리를 만들어 확인했다.
- 같은 파일 [3-20]은 `HAVING count(*) > =2`로 `>`와 `=` 사이에 공백이 있다. 따로 실행했을 때 오류 없이 97행이 나왔다.
- 같은 파일 노트의 `SELECT name,kor,eng,math,kor+eng+math, (math,kor+eng+math)/3 FROM student`는 `(math,kor+eng+math)/3`의 괄호 안이 올바른 식이 아니다. 따로 실행하니 `ORA-00907: 누락된 우괄호`가 났다. 노트의 예시 문장이다.
- `inner-join.sql`의 "2023년 입사한 사원의 이름, 직위, 입사일, 근무지, 부서명, 급여 등급" 주석 아래 쿼리는 `AND EXTRACT(year FROM hiredate)=2023` 줄이 주석 처리되고 `AND TO_CHAR(hiredate,'DAY')='금요일'`이 적용되어 있다. 실행하면 2023년 입사자가 아니라 금요일에 입사한 16명이 나온다. 2023년 조건으로 바꾸면 몇 행인지는 실행하지 못했다.
- `inner-join.sql`의 `loc<>'서울'`은 87행으로, 서울 근무 13명을 뺀 값이다. 파일 맨 위 `salgrade`의 `DROP TABLE`, `CREATE TABLE`, `INSERT`는 주석으로 막혀 있다. 주석을 풀고 실행하면 이미 있는 `salgrade`를 지우고 다시 만드는데, 그렇게 실행해 보지는 않았다.
- `outer-join.sql`에는 `CREATE TABLE aaa`, `CREATE TABLE bbb`와 `INSERT`가 주석 없이 들어 있다. 이미 `aaa`, `bbb`가 있는 상태에서 파일을 다시 실행하면 어떻게 되는지는 확인하지 못했다. 현재는 두 테이블 모두 5행이다.
- `outer-join.sql` 노트에 `FULL OUTER JOIN` 쿼리 예시는 없다. `FULL OUTER JOIN`과 "LEFT는 INTERSECT와 MINUS를 합친 것"이라는 설명은 실행해서 확인하지 못했다.
- `OracleProject_4`의 `EmpDAO.getConnection()`은 `catch(Exception ex) {}`가 비어 있다. `empdeptJoinData()`는 `comm`을 읽지 않아서 `EmpVO.comm`은 0이다.
- `OracleProject_4`의 `EmpDAO`에 계정과 비밀번호가 소스에 그대로 들어 있다.

</details>

<details>
<summary><b>오늘 정리</b></summary>

<br>

- 도서(`book`), 고객(`customer`), 주문(`orders`)은 주문 테이블로 연결한다. 고객 1명이 주문 여러 개를 한다.
- JOIN은 중복을 줄이려고 나눈 테이블을 공통 컬럼으로 연결해서 한 번에 조회하는 방법이다.
- INNER JOIN은 같은 값이 있는 행만 나오고, 등가 조인은 `=`, 비등가 조인은 `BETWEEN`이나 비교 연산자를 쓴다.
- ANSI 조인은 `FROM A JOIN B ON 조건`이고, 조인 조건 뒤에 `AND`로 다른 조건을 붙일 수 있다.
- 컬럼 이름이 같으면 `테이블명.컬럼` 또는 `별칭.컬럼`으로 구분한다.
- OUTER JOIN은 한쪽에만 있는 데이터도 나온다. 사원이 없는 부서(관리부)는 `LEFT`, `RIGHT OUTER JOIN`으로 101행에서 확인했다.
- 오라클 조인에서는 부족한 쪽에 `(+)`를 붙인다.
- `UNION`은 중복을 없애고, `UNION ALL`은 중복을 두며, `INTERSECT`는 공통, `MINUS`는 한쪽에만 있는 값이다.
- 조인 결과를 자바로 받을 때는 VO 안에 다른 VO를 넣어서 받는다.

</details>

---

## 5일차 | 2026.11.30 (월) | 서브쿼리 / 스칼라 서브쿼리 / 인라인뷰 / DDL / DML / 지니 차트 수집

<details>
<summary><b>서브쿼리 개념과 종류 (subquery.sql)</b></summary>

<br>

노트에는 서브쿼리를 SQL 문장 안에 포함되는 다른 SELECT 문장이라고 적었다. SQL 하나로 원하는 데이터를 조회하기 어려우면 먼저 필요한 데이터를 뽑고 그 결과로 최종 데이터를 조회한다. 서브쿼리가 먼저 필요한 데이터를 구해서 메인쿼리로 보내고, 메인쿼리가 최종 결과를 읽는다.

SQL을 하나로 합치는 이유는 자바에서 오라클로 SQL을 한 번만 보내면 되어서 속도가 빠르기 때문이라고 적었다. 장점은 자바 쪽 속도 문제로 많이 쓰고, 인라인뷰는 실제 테이블을 쓰지 않아서 보안이 되고 가독성이 좋다는 것이다. 단점은 SQL 문장이 길어지는 것이다.

종류는 다음과 같이 적었다.

| 종류 | 노트에 적은 내용 |
|---|---|
| 단일행 서브쿼리 | 결과가 1개. 비교 연산자 `=`, `<>`, `<`, `>`, `<=`, `>=` |
| 다중행 서브쿼리 | 결과가 여러 개. `IN`, `ANY`, `SOME`, `ALL`, `EXISTS` |
| 다중 열 서브쿼리 | 이름만 적었다 |
| 상관 서브쿼리 | 이름만 적었다 |
| 스칼라 서브쿼리 | `SELECT` 뒤. 컬럼 대신 쓰고 조인을 대신한다 |
| 인라인뷰 | `FROM` 뒤. 테이블 대신 쓴다 |

`WHERE` 뒤에 조건 값으로 쓰는 것이 일반 서브쿼리다. 사용처는 평균과 최대, 최소 비교, 존재 여부 확인, 다른 테이블 조건 검색이고 데이터 수정, 삭제, 추가에도 쓴다.

</details>

<details>
<summary><b>단일행 서브쿼리 (subquery.sql)</b></summary>

<br>

평균 급여보다 적게 받는 사원을 구하는 과정을 세 단계로 적었다. 먼저 평균을 구하고, 그 값으로 조회하고, 둘을 합친다.

```sql
SELECT ROUND(AVG(sal)) FROM emp;                  -- 4514000
SELECT * FROM emp WHERE sal<4514000;              -- 51행
SELECT * FROM emp WHERE sal<(SELECT ROUND(AVG(sal)) FROM emp);  -- 51행
```

서브쿼리로 합친 결과와 평균 값을 직접 적은 결과가 같다(51행). 단일행 서브쿼리의 다른 예는 다음과 같다.

```sql
-- 박도윤과 같은 직급
SELECT * FROM emp WHERE job=(SELECT job FROM emp WHERE ename='박도윤');
-- 개발부에서 근무하는 사원
SELECT * FROM emp WHERE DEPTNO=(SELECT deptno FROM dept WHERE dname='개발부');
-- 서울에서 근무하는 사원
SELECT * FROM emp WHERE deptno=(SELECT deptno FROM dept WHERE loc='서울');
-- 커미션을 받는 사원 중 가장 높은 급여를 받는 사람
SELECT * FROM emp WHERE sal=(SELECT MAX(sal) FROM emp WHERE comm IS NOT NULL);
-- 사원 수가 가장 많은 부서의 사원
SELECT * FROM emp
WHERE deptno=(SELECT deptno
              FROM (SELECT deptno FROM (SELECT deptno,COUNT(*) cnt
                                        FROM emp GROUP BY deptno ORDER BY cnt DESC)
                    WHERE rownum = 1));
-- 가장 비싼 책
SELECT bookname FROM book WHERE price=(SELECT MAX(price) FROM book);
```

| 쿼리 | 결과 |
|---|---|
| 박도윤과 같은 직급(과장) | 20행 |
| 개발부(deptno 50) 사원 | 12행. 조인으로 쓴 쿼리(`emp,dept WHERE ... AND dname='개발부'`)도 12행 |
| 서울(deptno 10) 사원 | 13행. `WHERE deptno='10'`으로 직접 쓴 쿼리도 13행 |
| 커미션 받는 사원 중 최고 급여 | MAX 7000000. 2행(차승민 1035, 권나은 1095) |
| 사원 수가 가장 많은 부서의 사원 | 부서 10의 13행 |
| 가장 비싼 책 | 인공지능 챗봇 개발(39000) |

노트에는 서브쿼리를 먼저 실행하고 그 결과를 받아서 메인쿼리를 실행한다고 적었다. 영업부의 평균 급여(부서 30, 4946154)보다 높은 사원을 구하는 문제와 각 부서의 최고, 최저 급여 문제는 쿼리를 쓰다 만 상태다. 이 부분은 "더 알아볼 것"에 적었다.

</details>

<details>
<summary><b>다중행 서브쿼리: IN, ANY, ALL, EXISTS (subquery.sql)</b></summary>

<br>

노트에는 결과가 여러 행이면 `IN`(전체 적용)이나 `ANY`/`SOME`/`ALL`(한 개 적용)을 쓴다고 적었다. 정리는 다음과 같다.

| 연산 | 노트에 적은 뜻 | 최대, 최소로 바꾸면 |
|---|---|---|
| `> ANY` | 하나라도 조건을 만족 | 최소값보다 크다 |
| `< ANY` | 하나라도 조건을 만족 | 최대값보다 작다 |
| `> ALL` | 모든 값이 조건을 만족 | 최대값보다 크다 |
| `< ALL` | 모든 값이 조건을 만족 | 최소값보다 작다 |

`EXISTS`는 결과가 존재하는지 확인한다. 노트에는 조건이 한 번 만족하면 다음 행을 보지 않아서 성능이 좋다고 적었다. `SELECT 1`은 조회하는 컬럼이 중요하지 않고 존재만 확인하는 것이라고 적었다.

```sql
-- 개발부 / 영업부 사원
SELECT * FROM emp
WHERE deptno IN (SELECT deptno FROM dept WHERE dname IN ('개발부','영업부'));
-- 구매 내역이 있는 회원 (IN / EXISTS)
SELECT * FROM customer WHERE custid IN(SELECT DISTINCT custid FROM orders);
SELECT * FROM customer cs WHERE EXISTS (SELECT * FROM orders os WHERE cs.custid=os.custid);
-- 사번이 1001,1005,1010인 사원의 근무지, 부서명
SELECT loc,dname FROM dept
WHERE deptno IN (SELECT deptno FROM emp WHERE empno IN (1001,1005,1010));
-- 10번 부서 사원들보다 급여가 많은 사원
SELECT * FROM emp WHERE sal>ANY(SELECT sal FROM emp WHERE deptno=10);
SELECT * FROM emp WHERE sal>ALL(SELECT sal FROM emp WHERE deptno=10);
SELECT * FROM emp WHERE sal<=ALL(SELECT sal FROM emp WHERE deptno=10);
-- 사원이 있는 부서 / 없는 부서
SELECT * FROM dept d WHERE EXISTS(SELECT 1 FROM emp e WHERE e.deptno=d.deptno);
SELECT * FROM dept d WHERE NOT EXISTS(SELECT 1 FROM emp e WHERE e.deptno=d.deptno);
```

| 쿼리 | 결과 |
|---|---|
| 개발부 / 영업부 사원 | 25행 |
| 서울 / 부산 근무 사원 | 26행 |
| 구매 내역이 있는 회원 (`IN`, `EXISTS`) | 둘 다 105행. 고객 전체와 같다 |
| 1001, 1005, 1010의 근무지, 부서명 | 서울 인사부, 부산 총무부, 대전 개발부 |
| `sal>ANY(10번 부서 급여)` | 98행 |
| `sal>ALL(10번 부서 급여)` | 2행(차승민, 권나은. 급여 7000000) |
| `sal<=ALL(10번 부서 급여)` | 2행(김민준, 김서윤. 급여 2800000) |
| 사원이 있는 부서 (`EXISTS`) | 8행 |
| 사원이 없는 부서 (`NOT EXISTS`) | 1행. 90 관리부, 제주 |
| 사원이 2명 이상인 부서 | 8행 |

10번 부서의 급여는 최소 2800000, 최대 6900000이다. `>ANY`는 최소보다 큰 98행, `>ALL`은 최대보다 큰 2행, `<=ALL`은 최소와 같은 2행이어서 노트의 설명과 맞다.

노트에는 `IN`은 값이 목록에 포함되는지(서브쿼리 결과값 비교), `EXISTS`는 메인 쿼리의 행과 연관된 존재 여부를 확인하는 것으로 정리했다. 마지막에 메인 쿼리가 `dept`의 부서번호를 조회하면 서브쿼리가 `emp`에서 같은 부서번호를 찾고, `EXISTS`는 존재하는 부서를, `NOT EXISTS`는 존재하지 않는 부서를 조회하는 그림을 그렸다.

노트에는 JOIN과 서브쿼리 구분도 적었다. JOIN은 테이블 두 개 이상에서 데이터를 가져오는 것이고, 서브쿼리는 SQL 여러 개를 묶어 한 번에 처리한다. 서브쿼리는 네트워크로 전송 1번, 수신 1번이면 되고 `SELECT`, `INSERT`, `UPDATE`, `DELETE`에 모두 쓴다.

</details>

<details>
<summary><b>스칼라 서브쿼리, 인라인뷰, ROWNUM (subquery2.sql)</b></summary>

<br>

스칼라 서브쿼리는 `SELECT` 뒤에서 컬럼 값을 구해 오는 방식이고, 노트에는 조인을 대신하고 반드시 결과가 한 개여야 한다고 적었다. 인라인뷰는 `FROM` 뒤에서 테이블을 대신한다.

```sql
-- 조인
SELECT empno , ename , job , dname , loc
FROM emp JOIN dept ON emp.deptno=dept.deptno;
-- 스칼라 서브쿼리
SELECT empno,ename,job,(SELECT dname FROM dept WHERE emp.deptno=dept.deptno) as dname,
                       (SELECT loc FROM dept WHERE emp.deptno=dept.deptno) as loc
FROM emp;
-- 사원 이름 / 근무하는 부서의 인원수
SELECT ename,deptno,(SELECT COUNT(*) FROM emp e2 WHERE e2.deptno=e1.deptno) as count
FROM emp e1;
-- 사원 이름, 급여 / 전체 평균 급여
SELECT ename,sal,(SELECT ROUND(AVG(sal)) FROM emp) as 전체사원평균급여 FROM emp;
-- 인라인뷰 : 급여 많은 순으로 5명
SELECT ename,sal,rownum
FROM (SELECT ename,sal FROM emp ORDER BY sal DESC)
WHERE rownum<=5;
```

조인 쿼리와 스칼라 서브쿼리는 둘 다 100행이고 첫 행이 1001 김민준 사원 인사부 서울로 같다. 부서 인원수는 김민준(부서 10)이 13이다. 평균 급여 열은 모든 행이 4514000이다. 급여 상위 5명은 다음과 같다.

| ename | sal | rownum |
|---|---|---|
| 차승민 | 7000000 | 1 |
| 권나은 | 7000000 | 2 |
| 손민성 | 6900000 | 3 |
| 차유정 | 6900000 | 4 |
| 권재윤 | 6800000 | 5 |

`rownum`은 조회된 결과에 순서대로 번호를 붙이는 가상 컬럼이다. 노트에 적은 것은 다음과 같다.

- 실제 테이블에 저장된 컬럼이 아니고 오라클이 임시로 만든다.
- `ORDER BY`보다 먼저 적용된다. 그래서 정렬한 뒤 상위 N개를 가져오려면 인라인뷰를 써서 정렬을 먼저 한다.
- Top-N(처음부터 몇 개)만 가능하고 중간(`rownum BETWEEN 11 AND 20`)은 안 된다.
- 쓰임새는 구매를 가장 많이 한 고객, 조회수가 많은 상품, 인기 순위이고, 페이징은 최근에는 `OFFSET`/`FETCH`를 쓴다.

따로 실행해서 확인했다. `FROM (SELECT ename,sal FROM emp ORDER BY sal DESC) WHERE rownum BETWEEN 11 AND 20`은 0행이다. 인라인뷰 없이 `FROM emp WHERE rownum<=5 ORDER BY sal DESC`는 `emp`의 앞 5명(rownum 1~5)만 뽑고 그 5명을 정렬해서 정시우(6500000), 박도윤, 이서준, 최예준, 김민준 순으로 나온다.

</details>

<details>
<summary><b>DDL: 테이블 만들기와 바꾸기 (subquery2.sql)</b></summary>

<br>

노트에는 `CREATE`는 데이터를 저장할 장소(테이블)를 만들고, `SEQUENCE`는 자동 증가 번호, `VIEW`는 `SELECT` 문장만 저장한 가상 테이블(보안), `INDEX`는 검색 속도 최적화, `FUNCTION`/`PROCEDURE`/`TRIGGER`는 오라클 프로그램이라고 적었다. 테이블은 자바의 클래스를 만드는 것에 빗댔다.

테이블 이름 규칙으로 노트에 적은 것은 다음과 같다.

- 같은 데이터베이스(XE) 안에서 유일해야 한다.
- 문자로 시작한다(알파벳, 한글). 한글은 리눅스에서 깨진다. 실제로는 대문자로 저장되고 `user_tables`에서 볼 수 있다.
- 테이블, 컬럼 이름은 30바이트까지다. 7~15자 정도로 `freeboard`, `goods`, `cart`처럼 쓴다.
- `SELECT`, `ORDER`, `WHERE` 같은 키워드는 쓸 수 없다.
- 숫자는 쓸 수 있지만 앞에는 못 쓰고, 특수문자는 `_`, `$`를 쓰고 보통 `_`를 쓴다.

데이터형은 다음과 같이 적었다.

| 데이터형 | 노트에 적은 내용 |
|---|---|
| CHAR | 고정 바이트, 1~2000바이트. 한글은 한 글자 3바이트. 남자/여자, 우편번호, y/n처럼 일정한 값. `CHAR(10)`에 'y'를 넣어도 10바이트를 쓴다 |
| VARCHAR2 | 가변, 1~4000바이트. 가장 많이 쓴다. 이미지 주소, 제목, 이름. `VARCHAR2(4000)`처럼 크기를 반드시 쓴다 |
| CLOB | 가변, 4기가. 줄거리, 자기소개, 게시판 내용, 레시피 |
| NUMBER | 노트에는 `NUMBER(8,2)`, `NUMBER(38,128)`을 적었다. `NUMBER(4)`는 0~9999, `NUMBER(8,2)`는 소수 2자리 |
| DATE / TIMESTAMP | `DATE`는 `SYSDATE`와 호환. `TIMESTAMP`는 올림픽 기록 같은 경우 |
| BLOB / BFILE | 이미지, 동영상, 증명사진 / 파일 형식. 사용 빈도가 거의 없다 |

제약조건은 `NOT NULL`(필수 입력), `UNIQUE`(중복 없음, NULL 허용, email/phone), `PRIMARY KEY`(`NOT NULL`+`UNIQUE`, 테이블마다 1개 이상), `FOREIGN KEY`(다른 테이블과 연결), `CHECK`(지정된 값만, 성별/장르 같은 콤보나 라디오), `DEFAULT`(`regdate DATE DEFAULT SYSDATE`, `hit NUMBER DEFAULT 0`)로 적었다. 설계는 개념적 설계(필요한 데이터 추출), 논리적 설계(데이터형, 제약조건), 물리적 설계(실제 크기 결정) 순서다.

기존 테이블을 복사해서 만드는 쿼리와 구조만 만드는 쿼리다.

```sql
CREATE TABLE emp_copy AS SELECT * FROM emp;
CREATE TABLE emp_dept AS
  SELECT emp.*,dname,loc FROM emp JOIN dept ON emp.deptno=dept.deptno;
-- 데이터 없이 구조만 (조건이 항상 거짓)
CREATE TABLE emp_empty AS SELECT * FROM emp WHERE 1=2;
RENAME emp_empty TO emp_empty2;   -- 이름 변경
DROP TABLE emp_empty2;            -- 삭제
TRUNCATE TABLE emp_dept;          -- 데이터만 삭제
```

노트에는 `TRUNCATE`는 자동 커밋이라 복구가 안 된다고 적었다. `DROP`은 삭제, `TRUNCATE`는 데이터 지우기, `RENAME`은 이름 변경이다.

`student` 테이블로 `ALTER`를 정리했다.

```sql
CREATE TABLE student(
    hakbun NUMBER,
    name VARCHAR2(7),
    kor NUMBER(3),
    math NUMBER(3),
    address VARCHAR2(200)
);
ALTER TABLE student ADD eng NUMBER(3);           -- 컬럼 추가
ALTER TABLE student MODIFY name VARCHAR2(51);    -- 컬럼 수정
ALTER TABLE student DROP COLUMN address;         -- 컬럼 삭제
DESC student;
```

노트에는 `name`이 바이트라서 한글 이름이 들어가려면 크기를 늘려야 하고, `address`는 필요가 없어서 지운다고 적었다. 이 파일의 DDL은 DB를 바꾸는 문장이라 다시 실행하지 않고 현재 DB에서 확인했다. `student`는 `HAKBUN NUMBER`, `NAME VARCHAR2(51)`, `KOR NUMBER(3)`, `MATH NUMBER(3)`, `ENG NUMBER(3)` 순서이고 `address` 컬럼은 없다. `eng`는 맨 뒤에 붙었다.

노트에 적은 DDL 정리는 `CREATE`, `ALTER`(`ADD`, `MODIFY`, `DROP COLUMN`), `DROP`, `TRUNCATE`, `RENAME`이다.

</details>

<details>
<summary><b>DML: INSERT, UPDATE, DELETE, 트랜잭션 (subquery2.sql)</b></summary>

<br>

노트에는 DML(187쪽)을 데이터 저장이라고 적고 웹 개발자는 CRUD라고 적었다.

- `INSERT`는 원하는 컬럼만(`INSERT INTO student(hakbun,name) VALUES(1,'이름')`) 또는 전체 컬럼을 넣는다.
- `UPDATE 테이블 SET 컬럼=값, ... [WHERE 컬럼=값]`에서 `WHERE`는 기본키로 거는 것이 좋다고 적었다.
- `DELETE FROM 테이블 [WHERE 컬럼=값]`.

```sql
INSERT INTO student VALUES(1,'홍길동',89,78,90);
INSERT INTO student VALUES(2,'심청이',80,70,80);
INSERT INTO student VALUES(3,'박문수',75,75,56);
INSERT INTO student VALUES(4,'이순신',78,89,55);
INSERT INTO student VALUES(5,'강감찬',56,67,78);
COMMIT;
SELECT hakbun,name,kor,eng,math,(kor+eng+math) "TOTAL" ,
       ROUND((kor+eng+math)/3,2) "AVG",
       RANK() OVER(ORDER BY (kor+eng+math) DESC) "rank"
FROM student;
-- 이순신 => 수학 점수 상향 요청
UPDATE student SET eng=67 WHERE hakbun=4;
DELETE FROM student;
ROLLBACK; -- 위에 있는 명령문을 취소
```

`COMMIT`을 하면 `ROLLBACK`은 적용이 안 된다고 적었다. 현재 DB의 `student`를 확인했다. 5행이고 이순신(4번)은 `kor 78, math 89, eng 67`이다. `DELETE`로 모두 지운 뒤 `ROLLBACK`을 해서 5행이 남은 것과 맞다. 입력 값은 컬럼 순서(`hakbun,name,kor,math,eng`)대로 들어가서 홍길동은 `math 78, eng 90`이다.

</details>

<details>
<summary><b>지니 차트 수집과 저장 (OracleProject_5)</b></summary>

<br>

지니뮤직 차트에서 곡 정보를 가져와 오라클에 저장하는 프로그램이다. 노트(`subquery2.sql` 맨 아래)에는 `genie_music` 테이블을 만든 DDL이 있고, 곡 정보를 적어 둔 주석(`1 유지 꿈꾸던 어른이 되었나요? ... 머무르`)이 있다.

```sql
CREATE TABLE genie_music(
    mno NUMBER,
    cno NUMBER,
    title VARCHAR2(2500),
    singer VARCHAR2(2000),
    album VARCHAR2(2000),
    poster VARCHAR2(300),
    state VARCHAR2(10),
    idcremment NUMBER,
    key VARCHAR2(50)
);
```

`MusicVO`는 컬럼과 같은 필드를 가진다(`mno, cno, idcrement`는 `int`, 나머지는 `String`). `MusicDAO`는 싱글턴이고 `genieInsert(MusicVO vo)`에서 `mno`는 `NVL(MAX(mno)+1,1)`로 직접 구한다.

```java
String sql="INSERT INTO genie_music VALUES("
        +"(SELECT NVL(MAX(mno)+1,1) FROM genie_music),"
        + "?,?,?,?,?,?,?,'')";
ps.setInt(1, vo.getCno());
ps.setString(2, vo.getTitle());
...
ps.executeUpdate(); // INSERT,UPDATE,DELETE
```

노트에는 `setInt`/`setString`으로 값을 넣으면 `''`가 자동으로 붙어서 SQL에 따로 쓰지 않아도 되고, `executeUpdate()`는 데이터를 바꿀 때(INSERT, UPDATE, DELETE), `executeQuery()`는 읽을 때(SELECT)라고 적었다.

`MusicDataCollection`은 Jsoup으로 차트 URL 7개(전체 `top200`과 장르별 6개, 날짜는 `ymd=20261129`)를 읽는다.

```java
Elements title=doc.select("table.list-wrap a.title");
Elements singer=doc.select("table.list-wrap a.artist");
Elements album=doc.select("table.list-wrap a.albumtitle");
Elements etc=doc.select("table.list-wrap span.rank");
Elements poster=doc.select("table.list-wrap a.cover img");
...
if(s.equals("유지")) {
    state="유지";
    id=0;
} else {
    state=s.replaceAll("[가-힣]", "");
    id=Integer.parseInt(s.replaceAll("[^0-9]", ""));
}
```

순위 변동 글자가 `유지`면 상태는 `유지`, 변동값은 0이다. 그 외에는 한글을 지운 값을 상태로, 숫자만 남긴 값을 변동값으로 저장한다.

이 프로그램은 실행하지 않았다. 사이트에 접속해서 DB에 행을 넣기 때문이다. 대신 이미 저장된 `genie_music`을 확인했다.

| 확인한 것 | 결과 |
|---|---|
| 전체 행 수 | 350 (7개 차트 x 50곡) |
| `cno`별 행 수 | 1~7이 각각 50 |
| `mno` 범위 | 1~350 |
| `mno` 1 | cno 1, 꿈꾸던 어른이 되었나요?, 머무르, 상태 유지, 변동 0 |
| `mno` 2, 3 | 체포하겠어(아일릿), NEON(A2O & A2O LITE). 둘 다 유지 |
| `state='유지'` | 138행 |
| `state`가 숫자 | 1(97행), 2(46행), 3(26행), 4(9행), 6(8행), 5(7행), 7(5행) 등 |
| `key IS NULL` | 350 (전체) |

</details>

<details>
<summary><b>JDBCProject (30일차 폴더)</b></summary>

<br>

저장소에 `(30일차)JDBCProject` 폴더가 있다. 사원 목록을 읽는 간단한 프로젝트다. `EmpDAO`에 싱글턴(`newInstance()`)과 `empListData()`가 있고 `SELECT empno,ename,job,sal FROM emp`를 `EmpVO` 리스트에 담는다. `DBUtil`은 연결과 닫기만 하는 별도 클래스다. `MainClass`를 실행하면 100줄이 출력된다. 첫 줄은 `1001 김민준 사원 2800000`, 둘째 줄은 `1002 이서준 대리 3200000`이다.

`EmpDAO` 주석에는 클래스 역할을 적었다. `~VO`는 테이블과 매칭되는 데이터형, `~DAO`는 데이터베이스 연결, `~Manager`는 외부 라이브러리(Jsoup, Open API), `~Service`는 윈도우나 브라우저로 전송하는 클래스다. `MainClass` 주석에는 JDBC, DBCP, ORM(MyBatis, JPA) 순서와 `findByEnameLike`, `findByNo` 같은 메소드 이름을 적었다.

</details>

<details>
<summary><b>실습</b></summary>

<br>

| 한 일 |
|---|
| `subquery.sql`에 서브쿼리 개념과 종류를 정리하고 평균 급여, 같은 직급, 개발부, 서울 근무 사원 등 단일행 서브쿼리를 풀었다 |
| 사원 수가 가장 많은 부서를 인라인뷰와 `rownum`으로 구해서 그 부서의 사원을 조회했다 |
| `IN`, `EXISTS`, `ANY`, `ALL`, `NOT EXISTS`로 다중행 서브쿼리를 실습했다 |
| `subquery2.sql`에서 스칼라 서브쿼리로 부서명, 근무지, 부서 인원수, 전체 평균 급여를 가져왔다 |
| 인라인뷰와 `rownum`으로 급여 상위 5명을 뽑았다 |
| `CREATE TABLE ... AS SELECT`, `RENAME`, `DROP`, `TRUNCATE`, `ALTER`로 테이블을 다뤘다 |
| `student` 테이블에 `INSERT`, `UPDATE`, `DELETE`, `ROLLBACK`을 실습했다 |
| `genie_music` 테이블을 만들고 `MusicVO`, `MusicDAO`, `MusicDataCollection`으로 지니 차트 7개를 저장하는 프로그램을 만들었다 |
| `(30일차)JDBCProject`에 `EmpDAO`, `EmpVO`, `DBUtil`, `MainClass`를 만들어 사원 목록을 출력했다 |

</details>

<details>
<summary><b>더 알아볼 것</b></summary>

<br>

- `subquery.sql` 10번(영업부의 평균 급여보다 높은 급여를 받는 사원)의 마지막 쿼리가 `WHERE sal>(S`에서 끊겨 있다. 같은 파일을 그대로 실행하면 이 쿼리와 뒤의 11번 `SELECT deptno, MAX(sal) ...`이 이어져서 `ORA-00907: 누락된 우괄호`가 난다. 평균 값 4946154는 따로 구한 쿼리(`WHERE deptno=30`)에서 나온다.
- 같은 파일 13번(전체 평균보다 낮은 급여 중 입사일이 가장 빠른 사원)의 마지막 쿼리는 `ROUND(AVG(sal)` 괄호가 닫히지 않고 `AND WHERE EXTRACT hiredate=...` 문법이 맞지 않아서 `ORA-00907`이 난다. 앞의 두 쿼리의 결과는 평균 4514000, 가장 빠른 입사일 2020-01-10이다.
- 같은 파일 11번, 12번(각 부서의 최고, 최저 급여를 받는 사원)은 부서별 `MAX(sal)`, `MIN(sal)`만 구하고 사원 조회까지 이어지지 않았다.
- `subquery.sql`의 9번(사원 수가 가장 많은 부서)은 부서 10, 20, 30, 40이 모두 13명인데 `ORDER BY cnt DESC` 뒤 `rownum=1`로 한 개만 가져왔다. 부서 10이 나왔지만 동점일 때 어느 부서가 먼저 오는지는 정해진 순서가 아니다.
- `subquery.sql`의 ANY/ALL 노트는 서로 어긋난 부분이 있다. 209~211줄 `ALL()` 설명에 `> ANY(10,20,30) => 가장 큰 값`, `< ANY(10,20,30) => 가장 작은 값`이라고 적었는데 ALL이어야 맞다. 342~343줄 예시 `<ANY(1000,2000,3000) => 1000`은 `< ANY`는 최대값이라고 적은 앞의 노트와 다르다. 따로 실행한 결과(`>ANY` 98행은 최소보다 큰 값, `>ALL` 2행은 최대보다 큰 값, `<=ALL` 2행은 최소와 같은 값)는 앞의 표와 맞다.
- `subquery.sql` 마지막 부분 노트의 "IN/ANT/ALL"은 `ANY`의 오타다.
- `subquery2.sql`의 UPDATE 위 주석은 "이순신 => 수학 점수 상향 요청"인데 쿼리는 `SET eng=67`이다. `eng`는 영어 컬럼이고 이순신의 수학(`math`)은 89다.
- `subquery2.sql`의 `CREATE TABLE`, `INSERT`, `DROP`은 DB를 바꾸는 문장이라 실행하지 않았다. 파일 순서대로면 `emp_copy`, `emp_dept`는 `DROP TABLE`로 지워졌을 텐데 현재 DB에는 `emp_copy` 100행, `emp_dept` 0행으로 남아 있다. 어떤 순서로 실행했는지는 알 수 없다.
- `subquery2.sql`의 `genie_music` DDL 컬럼은 `idcremment`(m이 두 개)이고 `MusicVO`의 필드와 주석은 `idcrement`다. `MusicDAO`가 컬럼 이름 없이 값만 넣어서 오류는 나지 않는다.
- `MusicDAO.genieInsert()`는 마지막 `key`에 `''`를 넣는다. 확인하니 `key` 350행이 모두 NULL이다. 오라클은 빈 문자열을 NULL로 저장한다.
- `genie_music`의 `state`는 `유지` 또는 숫자뿐이고 `idcremment`와 같은 숫자다. 코드에서 한글을 지우기 때문에 상승, 하락(순위 변동 방향)은 저장되지 않는다. 원래 차트에서 `span.rank`에 어떤 글자가 오는지는 사이트에 접속해서 확인하지 못했다.
- `MusicDataCollection.genie_music()`는 `catch(Exception ex)`가 비어 있어서 수집 중에 오류가 나도 아무것도 출력되지 않는다. `title.get(j)`가 `singer`, `album`보다 개수가 많거나 적을 때 어떻게 되는지는 실행하지 못했다.
- `MusicDataCollection`의 URL에는 `ymd=20261129`가 고정되어 있고 `System.out.println`에서 `(i+1)+""+title...`로 구분자 없이 이어 붙여 출력한다.
- `MusicDAO`, `(30일차)JDBCProject`의 `EmpDAO`, `DBUtil`에 계정과 비밀번호가 소스에 그대로 들어 있다.
- `(30일차)JDBCProject`의 `DBUtil`은 `EmpDAO`와 `MainClass`에서 쓰지 않는다. `EmpDAO`가 자체 연결 코드를 가지고 있다. `MainClass`의 `Map map=new HashMap(); Set set=map.keySet();`도 쓰이지 않는다.
- `subquery.sql`, `subquery2.sql`은 저장소의 `OracleProject_5`에 아직 올라가 있지 않다(그 폴더에는 `.sql` 파일이 없다). 내려받은 `2026-10-12-OracleStudy-master` 폴더의 `OracleProject_5`에는 `subquery-1.sql`, `subquery-2.sql`이 따로 있고 내용이 서로 다르다.

</details>

<details>
<summary><b>오늘 정리</b></summary>

<br>

- 서브쿼리는 SQL 안의 SELECT다. 서브쿼리가 먼저 실행되고 결과를 메인쿼리가 받는다. 자바에서 SQL을 한 번만 보내서 빠르다.
- 단일행 서브쿼리는 비교 연산자, 다중행은 `IN`, `ANY`, `ALL`, `EXISTS`와 쓴다.
- `>ANY`는 최소보다 크고 `>ALL`은 최대보다 크다. `<=ALL`은 최소 이하다.
- `EXISTS`는 존재 여부만 확인한다. 사원이 없는 부서는 `NOT EXISTS`로 구한다(90 관리부).
- 스칼라 서브쿼리는 `SELECT` 뒤에서 컬럼처럼 쓰고 결과가 한 개여야 한다. 인라인뷰는 `FROM` 뒤에서 테이블 대신 쓴다.
- `rownum`은 `ORDER BY`보다 먼저 적용되므로 상위 N개는 인라인뷰로 정렬한 다음에 자른다. 중간 범위(11~20)는 안 된다.
- DDL은 `CREATE`, `ALTER`, `DROP`, `TRUNCATE`, `RENAME`이다. `TRUNCATE`는 자동 커밋이라 복구가 안 된다.
- DML은 `INSERT`, `UPDATE`, `DELETE`이고 `COMMIT` 전에는 `ROLLBACK`으로 되돌릴 수 있다.
- 자바에서 `SELECT`는 `executeQuery()`, 데이터를 바꾸는 문장은 `executeUpdate()`다. 크롤링한 데이터는 `?`로 값을 넣어 INSERT한다.

</details>
