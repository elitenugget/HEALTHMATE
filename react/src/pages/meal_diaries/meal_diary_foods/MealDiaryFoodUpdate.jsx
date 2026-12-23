// 섭취 음식 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

import {MealFoodPicker, MealNutritionInputs} from './MealDiaryFoodCreate.jsx'

const initialForm = {
    meal_diary_id: '',
    food_id: '',
    serving_g: '',
    calories_kcal: '',
    carbohydrate_g: '',
    protein_g: '',
    fat_g: '',
}

function MealDiaryFoodUpdate({mealDiaryFoodId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(initialForm)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchMealDiaryFood = async () => {
            try {
                const response = await axios.get(`/api/meal-diary-foods/${mealDiaryFoodId}`, {
                    withCredentials: true,
                })
                setForm({
                    meal_diary_id: response.data.meal_diary_id,
                    food_id: response.data.food_id,
                    serving_g: response.data.serving_g,
                    calories_kcal: response.data.calories_kcal ?? '',
                    carbohydrate_g: response.data.carbohydrate_g ?? '',
                    protein_g: response.data.protein_g ?? '',
                    fat_g: response.data.fat_g ?? '',
                })
            } catch {
                setError('식단 음식 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchMealDiaryFood()
    }, [mealDiaryFoodId])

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
            meal_diary_id: Number(form.meal_diary_id),
            food_id: Number(form.food_id),
            serving_g: Number(form.serving_g),
            calories_kcal: form.calories_kcal === '' ? null : Number(form.calories_kcal),
            carbohydrate_g: form.carbohydrate_g === '' ? null : Number(form.carbohydrate_g),
            protein_g: form.protein_g === '' ? null : Number(form.protein_g),
            fat_g: form.fat_g === '' ? null : Number(form.fat_g),
        }
        try {
            await axios.put(`/api/meal-diary-foods/${mealDiaryFoodId}`, requestData, {
                withCredentials: true,
            })
            window.location.href = '/?page=meal_diaries&meal_diary_id=' + form.meal_diary_id + '&notice=updated'
        } catch (exception) {
            setError(exception.response?.status === 400
                ? '섭취량과 영양성분 입력값을 확인해 주세요.'
                : exception.response?.status === 404 ? '식단 또는 음식을 찾을 수 없습니다.'
                : exception.response?.status === 409 ? '식단 음식 저장 조건을 확인해 주세요.'
                : '식단 음식을 수정하지 못했습니다.')
            setSubmitting(false)
        }
    }

    if (loading) return <p>식단 음식 정보를 불러오는 중입니다.</p>

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>식단 음식 수정</h1>
            {error && <p role="alert">{error}</p>}
            <p>필수 입력 항목은 *로 표시됩니다.</p>
            <form onSubmit={handleSubmit}>
                <MealFoodPicker foodId={form.food_id} onSelect={(foodId) => setForm((current) => ({...current, food_id: foodId}))} />
                <label>섭취량(g) *<input type="number" min="0.01" max="999999.99" step="0.01" name="serving_g" value={form.serving_g}
                                    onChange={handleChange} required/></label>
                <MealNutritionInputs form={form} onChange={handleChange}/>
                <button type="submit" disabled={submitting}>{submitting ? '수정 중...' : '수정'}</button>
            </form>
            <a href={'/?page=meal_diaries&meal_diary_id=' + form.meal_diary_id}>식단으로 돌아가기</a>
        </section>
    )
}

export default MealDiaryFoodUpdate
