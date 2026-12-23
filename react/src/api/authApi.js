// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import apiClient from './apiClient.js'

// 회원가입 입력값을 기존 POST API에 전달합니다.
export function signUp(data) {
    return apiClient.post('/api/members', data)
}

// Spring Security 로그인에 필요한 아이디와 비밀번호를 폼 형식으로 전달합니다.
export function login(loginId, password) {
    const form = new URLSearchParams({login_id: loginId, password})
    return apiClient.post('/api/members/login', form)
}

// 로그아웃 API를 호출하여 서버 세션을 무효화합니다.
export function logout() {
    return apiClient.post('/api/members/logout')
}

// 현재 세션에 연결된 회원 정보를 요청합니다.
export function getCurrentMember(signal) {
    return apiClient.get('/api/members/me', {signal})
}
