// 수분 섭취 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useState} from 'react'
import {waterIntakeListUrl} from '../../api/waterIntakeApi.js'

function WaterIntakeCreate({ownerId}) {
    // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
    const params = new URLSearchParams(window.location.search)
    const date = params.get('date')
    const amount = params.get('intake_ml')
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(() => ({
        member_id: String(ownerId),
        intake_at: date ? `${date}T${new Date().toTimeString().slice(0, 5)}` : '',
        intake_ml: ['200', '300', '500'].includes(amount) ? amount : '',
        memo: '',
    }))
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    const handleChange = (event) => {
        const {name, value} = event.target
        setForm((previous) => ({...previous, [name]: value}))
    }

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')
        setSubmitting(true)

        try {
            const response = await axios.post('/api/water-intakes', {
                member_id: Number(form.member_id),
                intake_at: form.intake_at,
                intake_ml: Number(form.intake_ml),
                memo: form.memo || null,
            }, {withCredentials: true})
            window.location.href = waterIntakeListUrl(response.data.member_id, response.data.intake_at.slice(0, 10))
        } catch {
            setError('수분 섭취 기록을 등록하지 못했습니다.')
        } finally {
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>수분 섭취 등록</h1>
            {error && <p>{error}</p>}
            <form onSubmit={handleSubmit}>
                
                <p><label>섭취 시각 <input type="datetime-local" name="intake_at" required value={form.intake_at}
                                       onChange={handleChange}/></label></p>
                <p><label>섭취량(ml) <input type="number" name="intake_ml" min="1" max="9999999999" required
                                         value={form.intake_ml} onChange={handleChange}/></label></p>
                <p><label>메모 <input type="text" name="memo" maxLength="200" value={form.memo} onChange={handleChange}/></label>
                </p>
                <button type="submit" disabled={submitting}>{submitting ? '등록 중...' : '등록'}</button>
            </form>
            <p><a href={waterIntakeListUrl(params.get('member_id'), date)}>수분 섭취 목록으로</a></p>
        </section>
    )
}

export default WaterIntakeCreate
