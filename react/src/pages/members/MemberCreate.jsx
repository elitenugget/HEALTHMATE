// 회원 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import {signUp} from '../../api/authApi.js'
import {useState} from 'react'

const initialForm = {
    login_id: '',
    password: '',
    name: '',
    member_status: 'ACTIVE',
    birth_date: '',
    gender: '',
    height_cm: '',
    current_weight_kg: '',
    activity_level: '',
    profile_image_url: '',
    weight_unit: 'kg',
    length_unit: 'cm',
    language_code: 'ko',
}

function MemberCreate({signup = false}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(initialForm)
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    const handleChange = (event) => {
        const {name, value} = event.target
        setForm((currentForm) => ({...currentForm, [name]: value}))
    }

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    const handleSubmit = async (event) => {
        event.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError('')

        // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
        const requestData = {
            ...form,
            birth_date: form.birth_date || null,
            gender: form.gender || null,
            height_cm: form.height_cm === '' ? null : Number(form.height_cm),
            current_weight_kg:
                form.current_weight_kg === '' ? null : Number(form.current_weight_kg),
            activity_level: form.activity_level || null,
            profile_image_url: form.profile_image_url || null,
        }

        try {
            const response = await signUp(requestData)
            window.location.href = signup ? '/?page=login' : `/?member_id=${response.data.member_id}`
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 409 ? '이미 사용 중인 아이디입니다.'
                : status === 400 ? '필수 입력값을 확인해 주세요.'
                : status === 403 ? '보안 토큰을 확인할 수 없습니다.' : '회원을 등록하지 못했습니다.')
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>{signup ? '회원가입' : '회원 등록'}</h1>
            {error && <p>{error}</p>}
            <form onSubmit={handleSubmit}>
                <label>
                    로그인 아이디
                    <input name="login_id" value={form.login_id} onChange={handleChange} required/>
                </label>
                <label>
                    비밀번호
                    <input type="password" name="password" value={form.password} onChange={handleChange}
                           autoComplete="new-password" required/>
                </label>
                <label>
                    이름
                    <input name="name" value={form.name} onChange={handleChange} required/>
                </label>
                <label>
                    회원 상태
                    <select name="member_status" value={form.member_status} onChange={handleChange}>
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="INACTIVE">INACTIVE</option>
                        <option value="WITHDRAWN">WITHDRAWN</option>
                    </select>
                </label>
                <label>
                    생년월일
                    <input type="date" name="birth_date" value={form.birth_date} onChange={handleChange}/>
                </label>
                <label>
                    성별
                    <select name="gender" value={form.gender} onChange={handleChange}>
                        <option value="">선택 안 함</option>
                        <option value="MALE">MALE</option>
                        <option value="FEMALE">FEMALE</option>
                        <option value="OTHER">OTHER</option>
                    </select>
                </label>
                <label>
                    키(cm)
                    <input type="number" step="0.01" name="height_cm" value={form.height_cm} onChange={handleChange}/>
                </label>
                <label>
                    현재 체중(kg)
                    <input type="number" step="0.01" name="current_weight_kg" value={form.current_weight_kg}
                           onChange={handleChange}/>
                </label>
                <label>
                    활동 수준
                    <select name="activity_level" value={form.activity_level} onChange={handleChange}>
                        <option value="">선택 안 함</option>
                        <option value="LOW">LOW</option>
                        <option value="MODERATE">MODERATE</option>
                        <option value="HIGH">HIGH</option>
                    </select>
                </label>
                <label>
                    프로필 이미지 URL
                    <input name="profile_image_url" value={form.profile_image_url} onChange={handleChange}/>
                </label>
                <label>
                    체중 단위
                    <select name="weight_unit" value={form.weight_unit} onChange={handleChange}>
                        <option value="kg">kg</option>
                        <option value="lb">lb</option>
                    </select>
                </label>
                <label>
                    길이 단위
                    <select name="length_unit" value={form.length_unit} onChange={handleChange}>
                        <option value="cm">cm</option>
                        <option value="ft">ft</option>
                    </select>
                </label>
                <label>
                    언어 코드
                    <input name="language_code" value={form.language_code} onChange={handleChange} required/>
                </label>
                <button type="submit" disabled={submitting}>
                    {submitting ? '등록 중...' : '등록'}
                </button>
            </form>
            <a href={signup ? "/?page=login" : "/"}>{signup ? '로그인으로' : '목록으로'}</a>
        </section>
    )
}

export default MemberCreate
