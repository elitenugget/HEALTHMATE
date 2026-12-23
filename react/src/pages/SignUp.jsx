// 계정 정보, 개인 정보, 신체 정보를 단계별로 입력받아 기존 회원가입 API로 전달합니다.
import {useState} from 'react'
import {signUp} from '../api/authApi.js'

const steps = ['계정 정보', '개인 정보', '신체 정보']

function SignUp() {
    // 현재 진행 중인 회원가입 단계입니다.
    const [step, setStep] = useState(0)
    const [today] = useState(() => new Date().toLocaleDateString('sv-SE'))
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({
        login_id: '', password: '', name: '', birth_date: '',
        height_cm: '', current_weight_kg: '',
    })
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    function handleChange(event) {
        const {name, value} = event.target
        setForm((current) => ({...current, [name]: value}))
        setError('')
    }

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    async function handleSubmit(event) {
        event.preventDefault()
        if (submitting) return
        setError('')

        if (step === 0 && (!form.login_id.trim() || !form.password.trim()
            || new TextEncoder().encode(form.password).length > 72)) {
            setError('아이디와 비밀번호를 확인해 주세요. 비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.')
            return
        }
        if (step === 1 && !form.name.trim()) {
            setError('이름을 입력해 주세요.')
            return
        }

        if (step < steps.length - 1) {
            setStep(step + 1)
            return
        }

        setSubmitting(true)
        try {
            await signUp({
                ...form,
                birth_date: form.birth_date || null,
                height_cm: form.height_cm === '' ? null : Number(form.height_cm),
                current_weight_kg: form.current_weight_kg === '' ? null : Number(form.current_weight_kg),
            })
            window.location.href = '/?page=login'
        } catch (exception) {
            const status = exception.response?.status
            if (status === 409) {
                setStep(0)
                setError('이미 사용 중인 아이디입니다. 다른 아이디를 입력해 주세요.')
            } else {
                setError(status === 400 ? '입력값을 확인해 주세요.'
                    : status === 403 ? '보안 토큰을 확인할 수 없습니다. 다시 시도해 주세요.'
                    : '회원가입을 완료하지 못했습니다.')
            }
        } finally {
            setSubmitting(false)
        }
    }

    function previous() {
        setError('')
        setStep(step - 1)
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>회원가입</h1>
            <p aria-live="polite">{step + 1} / {steps.length} 단계 · {steps[step]}</p>
            {error && <p role="alert">{error}</p>}
            <form onSubmit={handleSubmit}>
                {step === 0 && (
                    <>
                        <label>로그인 아이디 *
                            <input name="login_id" maxLength="100" value={form.login_id}
                                   onChange={handleChange} autoComplete="username" required/>
                        </label>
                        <label>비밀번호 *
                            <input type="password" name="password" value={form.password}
                                   onChange={handleChange} autoComplete="new-password" required/>
                        </label>
                    </>
                )}
                {step === 1 && (
                    <>
                        <label>이름 *
                            <input name="name" maxLength="50" value={form.name}
                                   onChange={handleChange} autoComplete="name" required/>
                        </label>
                        <label>생년월일 (선택)
                            <input type="date" name="birth_date" max={today}
                                   value={form.birth_date} onChange={handleChange} autoComplete="bday"/>
                        </label>
                    </>
                )}
                {step === 2 && (
                    <>
                        <label>키(cm, 선택)
                            <input type="number" min="0.01" max="999.99" step="0.01" name="height_cm"
                                   value={form.height_cm} onChange={handleChange}/>
                        </label>
                        <label>현재 체중(kg, 선택)
                            <input type="number" min="0.01" max="999.99" step="0.01" name="current_weight_kg"
                                   value={form.current_weight_kg} onChange={handleChange}/>
                        </label>
                    </>
                )}
                {step > 0 && <button type="button" onClick={previous} disabled={submitting}>이전</button>}
                {' '}
                <button type="submit" disabled={submitting}>
                    {step < steps.length - 1 ? '다음' : submitting ? '가입 중...' : '회원가입'}
                </button>
            </form>
            <a href="/?page=login">로그인으로</a>
        </section>
    )
}

export default SignUp
