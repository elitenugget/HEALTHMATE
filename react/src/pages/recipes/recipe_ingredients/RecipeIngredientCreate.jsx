// 레시피 재료 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useState} from 'react'
import {MealFoodPicker} from '../../meal_diaries/meal_diary_foods/MealDiaryFoodCreate.jsx'

function RecipeIngredientCreate({recipeId}) {
    const recipeDetailUrl = `/?page=recipes&recipe_id=${recipeId}`
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({
        recipe_id: '', food_id: '', ingredient_amount_g: '', display_order: '',
    })
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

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
            const response = await axios.post('/api/recipe-ingredients', {
                recipe_id: Number(recipeId || form.recipe_id),
                food_id: Number(form.food_id),
                ingredient_amount_g: Number(form.ingredient_amount_g),
                display_order: Number(form.display_order),
            }, {withCredentials: true})
            window.location.href = recipeId ? recipeDetailUrl : `/?page=recipe_ingredients&recipe_ingredient_id=${response.data.recipe_ingredient_id}`
        } catch {
            setError('레시피 재료를 등록하지 못했습니다.')
        } finally {
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>레시피 재료 등록</h1>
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
                <button type="submit" disabled={submitting}>{submitting ? '등록 중...' : '등록'}</button>
            </form>
            <p><a href={recipeId ? recipeDetailUrl : "/?page=recipe_ingredients"}>{recipeId ? '레시피 상세로' : '레시피 재료 목록으로'}</a></p>
        </section>
    )
}

export default RecipeIngredientCreate
