// 입력한 아이디와 비밀번호를 서버로 보내 로그인하고 세션을 통해 페이지에 접근합니다.
import {useState} from 'react'
import {login} from '../api/authApi.js'

function Login() {
    const [loginId, setLoginId] = useState('')
    const [password, setPassword] = useState('')
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    async function handleSubmit(event) {
        event.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError('')
        try {
            await login(loginId.trim(), password)
            window.location.href = '/'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 401 ? '아이디 또는 비밀번호를 확인해 주세요.'
                : status === 403 ? '보안 토큰을 확인할 수 없습니다. 다시 시도해 주세요.'
                : '로그인하지 못했습니다.')
        } finally {
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>로그인</h1>
            {error && <p role="alert">{error}</p>}
            <form onSubmit={handleSubmit}>
                <label>로그인 아이디
                    <input name="login_id" value={loginId} onChange={(event) => setLoginId(event.target.value)}
                           autoComplete="username" required/>
                </label>
                <label>비밀번호
                    <input name="password" type="password" value={password}
                           onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" required/>
                </label>
                <button type="submit" disabled={submitting}>{submitting ? '로그인 중...' : '로그인'}</button>
            </form>
            <a href="/?page=signup">회원가입</a>
        </section>
    )
}

export default Login
