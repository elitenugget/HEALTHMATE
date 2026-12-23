// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 기존 Axios 호출에도 세션과 CSRF 토큰을 적용한다.
axios.interceptors.request.use(async (config) => {
    if (!config.url?.startsWith('/api/')) return config

    config.withCredentials = true
    const method = config.method?.toLowerCase()
    // 데이터를 변경하는 요청은 CSRF 토큰을 먼저 발급받아 헤더에 전달합니다.
    if (['post', 'put', 'patch', 'delete'].includes(method)) {
        const {data} = await axios.get('/api/members/csrf', {withCredentials: true})
        config.headers.set(data.header_name, data.token)
    }
    return config
})

export default axios
