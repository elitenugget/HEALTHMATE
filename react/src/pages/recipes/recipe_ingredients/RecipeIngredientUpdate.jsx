// 레시피 재료 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'
import {MealFoodPicker} from '../../meal_diaries/meal_diary_foods/MealDiaryFoodCreate.jsx'

function RecipeIngredientUpdate({recipeIngredientId, recipeId}) {
    const recipeDetailUrl = `/?page=recipes&recipe_id=${recipeId}`
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({
        recipe_id: '', food_id: '', ingredient_amount_g: '', display_order: '',
    })
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchRecipeIngredient = async () => {
            try {
                const response = await axios.get(`/api/recipe-ingredients/${recipeIngredientId}`, {
                    withCredentials: true,
                })
                setForm({
                    recipe_id: response.data.recipe_id,
                    food_id: response.data.food_id,
                    ingredient_amount_g: response.data.ingredient_amount_g,
                    display_order: response.data.display_order,
                })
            } catch {
                setError('레시피 재료 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchRecipeIngredient()
    }, [recipeIngredientId])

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
            await axios.put(`/api/recipe-ingredients/${recipeIngredientId}`, {
                recipe_id: Number(form.recipe_id),
                food_id: Number(form.food_id),
                ingredient_amount_g: Number(form.ingredient_amount_g),
                display_order: Number(form.display_order),
            }, {withCredentials: true})
            window.location.href = recipeId ? recipeDetailUrl : `/?page=recipe_ingredients&recipe_ingredient_id=${recipeIngredientId}`
        } catch {
            setError('레시피 재료를 수정하지 못했습니다.')
        } finally {
            setSubmitting(false)
        }
    }

    if (loading) return <p>레시피 재료 정보를 불러오는 중입니다.</p>

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>레시피 재료 수정</h1>
            {error && <p>{error}</p>}
            <form onSubmit={handleSubmit}>
                {!recipeId && <p><label>레시피 번호 <input type="number" name="recipe_id" min="1" required
                    value={form.recipe_id} onChange={handleChange}/></label></p>}
                <MealFoodPicker foodId={form.food_id}
                    onSelect={(foodId) => setForm((previous) => ({...previous, food_id: foodId}))}/>
                <p><label>사용량(g) <input type="number" name="ingredient_amount_g" min="0.01" max="999999.99" step="0.01"
                                        required value={form.ingredient_amount_g} onChange={handleChange}/></label></p>
                <p><label>표시 순서 <input type="number" name="display_order" min="1" required value={form.display_order}
                                       onChange={handleChange}/></label></p>
                <button type="submit" disabled={submitting}>{submitting ? '수정 중...' : '수정'}</button>
            </form>
            <p><a href={recipeId ? recipeDetailUrl : `/?page=recipe_ingredients&recipe_ingredient_id=${recipeIngredientId}`}>{recipeId ? '레시피 상세로' : '상세 화면으로'}</a></p>
        </section>
    )
}

export default RecipeIngredientUpdate
