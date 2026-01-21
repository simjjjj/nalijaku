-- 강사 테이블 생성 (기존 테이블이 있으면 컬럼 추가)
CREATE TABLE IF NOT EXISTS instructors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    region VARCHAR(20) NOT NULL,
    subtitle VARCHAR(200),
    image_url VARCHAR(500),
    profile_description TEXT,
    curriculum TEXT,
    education JSON,
    certificates JSON,
    experience JSON,
    awards JSON,
    is_featured BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_inst_name (name),
    INDEX idx_inst_region (region),
    INDEX idx_inst_is_featured (is_featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 기존 테이블에 컬럼 추가 (에러 무시)
SET @sql1 = IF((SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'instructors' AND COLUMN_NAME = 'education') = 0, 'ALTER TABLE instructors ADD COLUMN education JSON', 'SELECT 1');
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @sql2 = IF((SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'instructors' AND COLUMN_NAME = 'certificates') = 0, 'ALTER TABLE instructors ADD COLUMN certificates JSON', 'SELECT 1');
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

SET @sql3 = IF((SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'instructors' AND COLUMN_NAME = 'experience') = 0, 'ALTER TABLE instructors ADD COLUMN experience JSON', 'SELECT 1');
PREPARE stmt3 FROM @sql3;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;

SET @sql4 = IF((SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'instructors' AND COLUMN_NAME = 'awards') = 0, 'ALTER TABLE instructors ADD COLUMN awards JSON', 'SELECT 1');
PREPARE stmt4 FROM @sql4;
EXECUTE stmt4;
DEALLOCATE PREPARE stmt4;

-- 강사 초기 데이터 (중복 방지)
INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT * FROM (SELECT '이동연', '수원', '코딩으로 배우는 드론', '/강사소개/dongyeon.jpeg', false, NOW()) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '이동연' AND region = '수원');

INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT * FROM (SELECT '유한상', '충북', '대한드론협회 주강사 출신', '/강사소개/hansang.png', false, NOW()) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '유한상' AND region = '충북');

INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT * FROM (SELECT '임승원', '서울', '드론으로 세상을 열다', '/강사소개/seungwon.png', false, NOW()) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '임승원' AND region = '서울');

INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT * FROM (SELECT '이민상', '경남', '드론운용병 출신 강사', '/강사소개/minsang.png', true, NOW()) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '이민상' AND region = '경남');

-- 샘플 상세 정보 업데이트 (이민상 강사)
UPDATE instructors SET
    profile_description = '대한민국 공군 드론운용병 출신으로 실전 경험을 바탕으로 한 체계적인 드론 교육을 제공합니다.',
    education = JSON_ARRAY(
        JSON_OBJECT('school', '한국항공대학교', 'major', '항공운항학', 'degree', '학사', 'graduationYear', 2018),
        JSON_OBJECT('school', '서울대학교', 'major', '항공우주공학', 'degree', '석사', 'graduationYear', 2020)
    ),
    certificates = JSON_ARRAY(
        JSON_OBJECT('name', '초경량비행장치 조종자 증명(멀티콥터)', 'issuer', '국토교통부', 'issueDate', '2019-03'),
        JSON_OBJECT('name', '드론 교관 자격증', 'issuer', '한국드론협회', 'issueDate', '2020-06'),
        JSON_OBJECT('name', '항공무선통신사', 'issuer', '과학기술정보통신부', 'issueDate', '2019-08')
    ),
    experience = JSON_ARRAY(
        JSON_OBJECT('company', '대한민국 공군', 'position', '드론운용병', 'startDate', '2016-01', 'endDate', '2018-12', 'description', '군용 드론 운용 및 정찰 임무 수행'),
        JSON_OBJECT('company', '날리자쿠 드론교육원', 'position', '수석 강사', 'startDate', '2021-03', 'endDate', '현재', 'description', '드론 조종 교육 및 커리큘럼 개발'),
        JSON_OBJECT('company', 'SKY드론아카데미', 'position', '전임 강사', 'startDate', '2019-01', 'endDate', '2021-02', 'description', '초중급 드론 조종 교육')
    ),
    awards = JSON_ARRAY(
        JSON_OBJECT('name', '대한민국 드론 대회 1위', 'issuer', '한국드론협회', 'awardDate', '2020-11', 'description', '레이싱 드론 부문'),
        JSON_OBJECT('name', '우수 교관상', 'issuer', '국토교통부', 'awardDate', '2022-12', 'description', '드론 교육 발전 공로'),
        JSON_OBJECT('name', '국방부 장관 표창', 'issuer', '국방부', 'awardDate', '2018-11', 'description', '드론 운용 우수 성과')
    )
WHERE name = '이민상' AND region = '경남';

-- 샘플 상세 정보 업데이트 (유한상 강사)
UPDATE instructors SET
    profile_description = '대한드론협회 주강사 출신으로 10년 이상의 드론 교육 경력을 보유하고 있습니다.',
    education = JSON_ARRAY(
        JSON_OBJECT('school', '충북대학교', 'major', '전자공학', 'degree', '학사', 'graduationYear', 2010)
    ),
    certificates = JSON_ARRAY(
        JSON_OBJECT('name', '초경량비행장치 조종자 증명', 'issuer', '국토교통부', 'issueDate', '2012-05'),
        JSON_OBJECT('name', '드론 교관 자격증', 'issuer', '대한드론협회', 'issueDate', '2013-08')
    ),
    experience = JSON_ARRAY(
        JSON_OBJECT('company', '대한드론협회', 'position', '주강사', 'startDate', '2013-01', 'endDate', '2020-12', 'description', '드론 조종 교육 및 자격증 과정 운영'),
        JSON_OBJECT('company', '날리자쿠 드론교육원', 'position', '수석 강사', 'startDate', '2021-01', 'endDate', '현재', 'description', '전문 드론 교육 프로그램 운영')
    ),
    awards = JSON_ARRAY(
        JSON_OBJECT('name', '우수 강사상', 'issuer', '대한드론협회', 'awardDate', '2019-12', 'description', '드론 교육 우수 성과')
    )
WHERE name = '유한상' AND region = '충북';

-- 샘플 상세 정보 업데이트 (이동연 강사)
UPDATE instructors SET
    profile_description = '코딩과 드론을 결합한 창의적인 교육 프로그램을 개발하고 운영하는 전문 강사입니다.',
    education = JSON_ARRAY(
        JSON_OBJECT('school', '경기대학교', 'major', '컴퓨터공학', 'degree', '학사', 'graduationYear', 2015),
        JSON_OBJECT('school', '한국항공대학교', 'major', '항공전자공학', 'degree', '석사', 'graduationYear', 2017)
    ),
    certificates = JSON_ARRAY(
        JSON_OBJECT('name', '초경량비행장치 조종자 증명', 'issuer', '국토교통부', 'issueDate', '2016-08'),
        JSON_OBJECT('name', '드론 교관 자격증', 'issuer', '한국드론협회', 'issueDate', '2017-11'),
        JSON_OBJECT('name', '정보처리기사', 'issuer', '한국산업인력공단', 'issueDate', '2014-05')
    ),
    experience = JSON_ARRAY(
        JSON_OBJECT('company', '코딩드론아카데미', 'position', '교육 팀장', 'startDate', '2018-03', 'endDate', '2021-02', 'description', '코딩 드론 교육 프로그램 개발 및 운영'),
        JSON_OBJECT('company', '날리자쿠 드론교육원', 'position', '수석 강사', 'startDate', '2021-03', 'endDate', '현재', 'description', '코딩 기반 드론 교육 및 청소년 대상 교육'),
        JSON_OBJECT('company', '삼성전자', 'position', '소프트웨어 엔지니어', 'startDate', '2015-01', 'endDate', '2018-02', 'description', 'IoT 디바이스 소프트웨어 개발')
    ),
    awards = JSON_ARRAY(
        JSON_OBJECT('name', '우수 교육 프로그램상', 'issuer', '경기도교육청', 'awardDate', '2020-11', 'description', '코딩 드론 교육 프로그램'),
        JSON_OBJECT('name', '혁신 강사상', 'issuer', '한국드론협회', 'awardDate', '2022-06', 'description', '창의적 교육 방법론 개발')
    )
WHERE name = '이동연' AND region = '수원';

-- 샘플 상세 정보 업데이트 (임승원 강사)
UPDATE instructors SET
    profile_description = '드론을 통해 새로운 세상을 열어가는 열정적인 교육자입니다. 초보자부터 전문가까지 모두를 위한 맞춤형 교육을 제공합니다.',
    education = JSON_ARRAY(
        JSON_OBJECT('school', '서울대학교', 'major', '기계항공공학', 'degree', '학사', 'graduationYear', 2012),
        JSON_OBJECT('school', 'KAIST', 'major', '항공우주공학', 'degree', '석사', 'graduationYear', 2014)
    ),
    certificates = JSON_ARRAY(
        JSON_OBJECT('name', '초경량비행장치 조종자 증명(멀티콥터)', 'issuer', '국토교통부', 'issueDate', '2014-06'),
        JSON_OBJECT('name', '초경량비행장치 조종자 증명(헬리콥터)', 'issuer', '국토교통부', 'issueDate', '2015-03'),
        JSON_OBJECT('name', '드론 교관 자격증', 'issuer', '한국드론협회', 'issueDate', '2015-09'),
        JSON_OBJECT('name', '항공무선통신사', 'issuer', '과학기술정보통신부', 'issueDate', '2014-11')
    ),
    experience = JSON_ARRAY(
        JSON_OBJECT('company', '한국항공우주연구원', 'position', '연구원', 'startDate', '2014-03', 'endDate', '2017-12', 'description', '무인항공기 시스템 연구 개발'),
        JSON_OBJECT('company', '스카이드론', 'position', '교육 이사', 'startDate', '2018-01', 'endDate', '2020-12', 'description', '드론 교육 사업 총괄 및 커리큘럼 개발'),
        JSON_OBJECT('company', '날리자쿠 드론교육원', 'position', '수석 강사', 'startDate', '2021-01', 'endDate', '현재', 'description', '전문 드론 교육 및 자격증 과정 운영')
    ),
    awards = JSON_ARRAY(
        JSON_OBJECT('name', '대한민국 드론 엑스포 우수상', 'issuer', '국토교통부', 'awardDate', '2019-10', 'description', '드론 교육 콘텐츠 부문'),
        JSON_OBJECT('name', '최우수 교관상', 'issuer', '한국드론협회', 'awardDate', '2020-12', 'description', '드론 교육 발전 공로'),
        JSON_OBJECT('name', '교육부 장관 표창', 'issuer', '교육부', 'awardDate', '2021-08', 'description', '창의적 드론 교육 프로그램 개발')
    )
WHERE name = '임승원' AND region = '서울';
