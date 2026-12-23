// 음식 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function FoodUpdate({foodId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchFood = async () => {
            try {
                const response = await axios.get(`/api/foods/${foodId}`, {
                    withCredentials: true,
                })
                const food = response.data
                setForm({
                    food_name: food.food_name ?? '',
                    food_category: food.food_category ?? '',
                    serving_size_g: food.serving_size_g ?? '',
                    calories_kcal: food.calories_kcal ?? '',
                    carbohydrate_g: food.carbohydrate_g ?? '',
                    protein_g: food.protein_g ?? '',
                    fat_g: food.fat_g ?? '',
                    sugar_g: food.sugar_g ?? '',
                    sodium_mg: food.sodium_mg ?? '',
                    is_public: food.is_public ?? true,
                    created_by_member_id: food.created_by_member_id ?? '',
                })
            } catch {
                setError('수정할 음식 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }

        fetchFood()
    }, [foodId])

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
            await axios.put(`/api/foods/${foodId}`, requestData, {
                withCredentials: true,
            })
            window.location.href = `/?page=foods&food_id=${foodId}` + '&notice=updated'
        } catch (exception) {
            const status = exception.response?.status
            setError(status === 400 ? '입력값을 확인해 주세요.' : status === 404 ? '대상 기록을 찾을 수 없습니다.' : status === 409 ? '중복 또는 관련 기록 때문에 처리할 수 없습니다.' : '음식을 수정하지 못했습니다.')
            setSubmitting(false)
        }
    }

    if (loading) {
        return <p>수정할 음식 정보를 불러오는 중입니다.</p>
    }

    if (error && !form) {
        return <p>{error}</p>
    }

    if (!form) {
        return <p>수정할 음식 정보가 없습니다.</p>
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>음식 수정</h1>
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
                    {submitting ? '수정 중...' : '수정'}
                </button>
            </form>
            <a href={`/?page=foods&food_id=${foodId}`}>상세로</a>
            {' | '}
            <a href="/?page=foods">목록으로</a>
        </section>
    )
}

export default FoodUpdate
