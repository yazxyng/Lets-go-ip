-- 서버를 켤 때마다 실행한다. 여러 번 실행해도 결과가 같아야 한다.
create schema if not exists app;
-- 토큰은 login_sessions로 옮겼다. (로그인 추가)
alter table if exists app.users drop column if exists token;
