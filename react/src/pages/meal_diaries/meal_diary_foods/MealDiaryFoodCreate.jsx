// 섭취 음식 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

export function MealFoodPicker({foodId, onSelect}) {
    // 조회한 음식 목록을 저장합니다.
    const [foods, setFoods] = useState([])
    // 검색창에 입력한 검색어입니다.
    const [keyword, setKeyword] = useState('')
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()
        axios.get('/api/foods', {withCredentials: true, signal: request.signal})
            .then(({data}) => setFoods(data))
            .catch(() => {
                if (!request.signal.aborted) setError('음식 목록을 불러오지 못했습니다.')
            })
        return () => request.abort()
    }, [])

    const search = keyword.trim().toLowerCase()
    const selected = foods.find((food) => String(food.food_id) === String(foodId))
    const matches = foods.filter((food) => (food.food_name ?? '').toLowerCase().includes(search))

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <fieldset>
            <legend>음식 선택</legend>
            <label>음식명 검색<input type="search" value={keyword} onChange={(event) => setKeyword(event.target.value)} /></label>
            {error && <p role="alert">{error}</p>}
            <label>검색 결과 * *
                <select name="food_id" value={foodId} required onChange={(event) => onSelect(event.target.value)}>
                    <option value="">음식을 선택하세요</option>
                    {selected && !matches.includes(selected) && <option value={selected.food_id}>{selected.food_name}</option>}
                    {matches.map((food) => <option key={food.food_id} value={food.food_id}>{food.food_name}</option>)}
                </select>
            </label>
            {!error && search && matches.length === 0 && <p>검색 조건에 맞는 음식이 없습니다.</p>}
        </fieldset>
    )
}

export function MealNutritionInputs({form, onChange}) {
    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <>
            <label>열량(kcal) *
                <input type="number" min="0" max="999999.99" step="0.01" name="calories_kcal"
                       value={form.calories_kcal} onChange={onChange} required/>
            </label>
            <label>탄수화물(g) *
                <input type="number" min="0" max="999999.99" step="0.01" name="carbohydrate_g"
                       value={form.carbohydrate_g} onChange={onChange} required/>
            </label>
            <label>단백질(g) *
                <input type="number" min="0" max="999999.99" step="0.01" name="protein_g"
                       value={form.protein_g} onChange={onChange} required/>
            </label>
            <label>지방(g) *
                <input type="number" min="0" max="999999.99" step="0.01" name="fat_g"
                       value={form.fat_g} onChange={onChange} required/>
            </label>
        </>
    )
}

const initialForm = {
    food_id: '',
    serving_g: '',
    calories_kcal: '',
    carbohydrate_g: '',
    protein_g: '',
    fat_g: '',
}

function MealDiaryFoodCreate({mealDiaryId}) {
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
        if (submitting || !mealDiaryId || !form.food_id) return
        setSubmitting(true)
        setError('')

        // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
        const requestData = {
            meal_diary_id: Number(mealDiaryId),
            food_id: Number(form.food_id),
            serving_g: Number(form.serving_g),
            calories_kcal: form.calories_kcal === '' ? null : Number(form.calories_kcal),
            carbohydrate_g: form.carbohydrate_g === '' ? null : Number(form.carbohydrate_g),
            protein_g: form.protein_g === '' ? null : Number(form.protein_g),
            fat_g: form.fat_g === '' ? null : Number(form.fat_g),
        }

        try {
            await axios.post('/api/meal-diary-foods', requestData, {
                withCredentials: true,
            })
            window.location.href = '/?page=meal_diaries&meal_diary_id=' + requestData.meal_diary_id + '&notice=created'
        } catch (exception) {
            setError(exception.response?.status === 400
                ? '섭취량과 영양성분 입력값을 확인해 주세요.'
                : exception.response?.status === 404 ? '식단 또는 음식을 찾을 수 없습니다.'
                : exception.response?.status === 409 ? '식단 음식 저장 조건을 확인해 주세요.'
                : '식단 음식을 등록하지 못했습니다.')
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 음식 등록</h1>
            {error && <p role="alert">{error}</p>}
            <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
                {!mealDiaryId && <p>식단 상세에서 음식 추가를 선택하세요.</p>}
                <MealFoodPicker foodId={form.food_id} onSelect={(foodId) => setForm((current) => ({...current, food_id: foodId}))} />
                <label>섭취량(g) *<input type="number" min="0.01" max="999999.99" step="0.01" name="serving_g" value={form.serving_g}
                                    onChange={handleChange} required/></label>
                <MealNutritionInputs form={form} onChange={handleChange}/>
                <button type="submit" disabled={submitting || !mealDiaryId || !form.food_id}>{submitting ? '등록 중...' : '등록'}</button>
            </form>
            <a href={mealDiaryId ? '/?page=meal_diaries&meal_diary_id=' + mealDiaryId : '/?page=meal_diaries'}>취소</a>
        </section>
    )
}

export default MealDiaryFoodCreate
