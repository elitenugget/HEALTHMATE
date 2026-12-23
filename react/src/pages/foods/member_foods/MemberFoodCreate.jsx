// 내 음식 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {MealFoodPicker} from '../../meal_diaries/meal_diary_foods/MealDiaryFoodCreate.jsx'
import {useState} from 'react'

const initialForm = {
    member_id: '',
    food_id: '',
    nickname: '',
    default_serving_g: '',
    is_favorite: false,
}

function MemberFoodCreate({ownerId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(() => ({
        ...initialForm,
        member_id: String(ownerId),
    }))
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    const handleChange = (event) => {
        const {name, value, type, checked} = event.target
        setForm((currentForm) => ({
            ...currentForm,
            [name]: type === 'checkbox' ? checked : value,
        }))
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
            member_id: Number(form.member_id),
            food_id: Number(form.food_id),
            nickname: form.nickname || null,
            default_serving_g: form.default_serving_g === ''
                ? null
                : Number(form.default_serving_g),
        }

        try {
            const response = await axios.post('/api/member-foods', requestData, {
                withCredentials: true,
            })
            window.location.href = `/?page=foods&section=member_foods&member_food_id=${response.data.member_food_id}` + '&notice=created'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '개인 음식을 등록하지 못했습니다.')
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>개인 음식 등록</h1>
            {error && <p role="alert">{error}</p>}
            <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
                
                <MealFoodPicker foodId={form.food_id} onSelect={(foodId) => setForm((current) => ({...current, food_id: foodId}))} />
                <label>
                    별칭 (선택)
                    <input type="text" maxLength="100" name="nickname" value={form.nickname} onChange={handleChange}/>
                </label>
                <label>
                    기본 섭취량(g, 선택)
                    <input type="number" min="0.01" max="999999.99" step="0.01" name="default_serving_g"
                           value={form.default_serving_g} onChange={handleChange}/>
                </label>
                <label>
                    즐겨찾기
                    <input type="checkbox" name="is_favorite" checked={form.is_favorite} onChange={handleChange}/>
                </label>
                <button type="submit" disabled={submitting}>
                    {submitting ? '등록 중...' : '등록'}
                </button>
            </form>
            <a href={`/?page=foods&section=member_foods&member_id=${encodeURIComponent(form.member_id)}`}>취소 · 개인 음식 목록으로</a>
        </section>
    )
}

export default MemberFoodCreate
