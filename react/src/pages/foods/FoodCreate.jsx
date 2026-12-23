// 음식 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useState} from 'react'

const initialForm = {
    food_name: '',
    food_category: '',
    serving_size_g: '',
    calories_kcal: '',
    carbohydrate_g: '',
    protein_g: '',
    fat_g: '',
    sugar_g: '',
    sodium_mg: '',
    is_public: true,
    created_by_member_id: '',
}

function FoodCreate({ownerId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(() => ({...initialForm, created_by_member_id: String(ownerId)}))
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

    // 선택 숫자 입력값이 비어 있으면 null, 값이 있으면 숫자로 변환합니다.
    const toOptionalNumber = (value) => (value === '' ? null : Number(value))

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    const handleSubmit = async (event) => {
        event.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError('')

        // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
        const requestData = {
            ...form,
            food_category: form.food_category || null,
            serving_size_g: Number(form.serving_size_g),
            calories_kcal: Number(form.calories_kcal),
            carbohydrate_g: Number(form.carbohydrate_g),
            protein_g: Number(form.protein_g),
            fat_g: Number(form.fat_g),
            sugar_g: toOptionalNumber(form.sugar_g),
            sodium_mg: toOptionalNumber(form.sodium_mg),
            created_by_member_id: toOptionalNumber(form.created_by_member_id),
        }

        try {
            const response = await axios.post('/api/foods', requestData, {
                withCredentials: true,
            })
            window.location.href = `/?page=foods&food_id=${response.data.food_id}` + '&notice=created'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '음식을 등록하지 못했습니다.')
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>음식 등록</h1>
            {error && <p role="alert">{error}</p>}
            <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
                <label>
                    음식명 *
                    <input type="text" name="food_name" maxLength="150" value={form.food_name} onChange={handleChange}
                           required/>
                </label>
                <label>
                    음식 분류
                    <input type="text" name="food_category" maxLength="50" value={form.food_category}
                           onChange={handleChange}/>
                </label>
                <label>
                    기준량(g) *
                    <input type="number" min="0.01" max="999999.99" step="0.01" name="serving_size_g"
                           value={form.serving_size_g} onChange={handleChange} required/>
                </label>
                <label>
                    열량(kcal) *
                    <input type="number" min="0" max="999999.99" step="0.01" name="calories_kcal"
                           value={form.calories_kcal} onChange={handleChange} required/>
                </label>
                <label>
                    탄수화물(g) *
                    <input type="number" min="0" max="999999.99" step="0.01" name="carbohydrate_g"
                           value={form.carbohydrate_g} onChange={handleChange} required/>
                </label>
                <label>
                    단백질(g) *
                    <input type="number" min="0" max="999999.99" step="0.01" name="protein_g" value={form.protein_g}
                           onChange={handleChange} required/>
                </label>
                <label>
                    지방(g) *
                    <input type="number" min="0" max="999999.99" step="0.01" name="fat_g" value={form.fat_g}
                           onChange={handleChange} required/>
                </label>
                <label>
                    당류(g)
                    <input type="number" min="0" max="999999.99" step="0.01" name="sugar_g" value={form.sugar_g}
                           onChange={handleChange}/>
                </label>
                <label>
                    나트륨(mg)
                    <input type="number" min="0" max="999999.99" step="0.01" name="sodium_mg" value={form.sodium_mg}
                           onChange={handleChange}/>
                </label>
                
                <label>
                    공개
                    <input type="checkbox" name="is_public" checked={form.is_public} onChange={handleChange}/>
                </label>
                <button type="submit" disabled={submitting}>
                    {submitting ? '등록 중...' : '등록'}
                </button>
            </form>
            <a href={`/?page=foods&member_id=${encodeURIComponent(form.created_by_member_id)}`}>목록으로</a>
        </section>
    )
}

export default FoodCreate
