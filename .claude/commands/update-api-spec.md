백엔드 API 변경사항을 프론트엔드 API_SPEC.md에 반영한다.

## 작업 순서

1. 변경 파일 감지: `git diff --name-only main` 또는 `git diff --name-only HEAD`로 변경된 파일 중 컨트롤러(`*Controller.java`)와 DTO(`*DTO.java`, `*Request.java`, `*Response.java`) 파일만 추린다.
2. 변경된 파일만 읽기: 감지된 컨트롤러/DTO 파일의 내용을 읽는다.
3. 현재 API_SPEC.md 읽기: `/Users/choiseunghun/Developer/SeungHun/HeavyOrder/HeavyOrderFrontend/API_SPEC.md` 파일을 읽는다.
4. 변경사항 파악: 변경된 컨트롤러/DTO와 API_SPEC.md를 비교하여 불일치하는 부분을 찾는다.
5. API_SPEC.md 업데이트: 변경이 필요한 부분만 수정한다. 기존 문서 형식과 구조를 유지한다.

## 업데이트 범위

$ARGUMENTS

인자가 있으면 해당 키워드와 관련된 API만 확인하고 업데이트한다. (예: "order", "inventory")
인자가 없으면 git diff 기반으로 변경된 API만 업데이트한다.

## 주의사항

- API_SPEC.md의 기존 형식(마크다운 구조, TypeScript 타입 표기 방식)을 그대로 따른다.
- 엔드포인트 상세 명세와 하단의 TypeScript 타입 정의, API 엔드포인트 요약표를 모두 동기화한다.
- 새로운 엔드포인트가 추가된 경우 적절한 섹션에 추가한다.
- 삭제된 엔드포인트가 있으면 제거한다.
- 변경사항이 없으면 "API_SPEC.md가 최신 상태입니다."라고 알려준다.
