// 레시피 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'
import {getRecipeIngredients} from '../../api/recipeIngredientApi.js'

function RecipeDetail({recipeId, ownerId}) {
    // 조회한 레시피 정보를 저장합니다.
    const [recipe, setRecipe] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 조회한 레시피 재료 목록을 저장합니다.
    const [ingredients, setIngredients] = useState(null)
    const [foodNames, setFoodNames] = useState(new Map())
    const [ingredientError, setIngredientError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
        const fetchRecipe = async () => {
            try {
                const response = await axios.get(`/api/recipes/${recipeId}`, {withCredentials: true})
                setRecipe(response.data)
            } catch {
                setError('레시피 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchRecipe()
    }, [recipeId])

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()
        const options = {withCredentials: true, signal: request.signal}
        // API로 필요한 목록을 조회하고 화면 상태에 반영합니다.
        async function fetchIngredients() {
            try {
                const rows = await getRecipeIngredients(recipeId, request.signal)
                const foodIds = [...new Set(rows.map((row) => row.food_id))]
                // 재료의 음식명을 불러오고 조회 실패도 개별 처리합니다.
                const names = await Promise.allSettled(foodIds.map((id) => axios.get(`/api/foods/${id}`, options)))
                if (request.signal.aborted) return

                const foodNamesById = new Map()
                names.forEach((entry, index) => {
                    if (entry.status === 'fulfilled') {
                        foodNamesById.set(foodIds[index], entry.value.data.food_name)
                    }
                })
                setFoodNames(foodNamesById)
                setIngredients(rows)
            } catch {
                if (!request.signal.aborted) setIngredientError('재료 목록을 불러오지 못했습니다.')
            }
        }
        fetchIngredients()
        return () => request.abort()
    }, [recipeId])

    if (loading) return <p>레시피 상세 정보를 불러오는 중입니다.</p>
    if (error) return <p>{error}</p>
    if (!recipe) return <p>레시피가 없습니다.</p>


    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>{recipe.recipe_name}</h1>
            <dl>
                <dt>설명</dt>
                <dd>{recipe.description || '-'}</dd>
                <dt>기준 인분</dt>
                <dd>{recipe.total_serving_count}인분</dd>
                <dt>공개 여부</dt>
                <dd>{recipe.is_public ? '공개' : '비공개'}</dd>
            </dl>
            <p>{recipe.member_id === ownerId && <a href={`/?page=recipes&mode=update&recipe_id=${recipe.recipe_id}`}>수정</a>}</p>
            <p>{recipe.member_id === ownerId && <a href={`/?page=recipes&mode=delete&recipe_id=${recipe.recipe_id}`}>삭제</a>}</p>
            <section>
                <h2>재료</h2>
                <p>{recipe.member_id === ownerId && <a href={`/?page=recipe_ingredients&mode=create&recipe_id=${recipe.recipe_id}`}>재료 추가</a>}</p>
                {ingredientError && <p role="alert">{ingredientError}</p>}
                {!ingredientError && ingredients === null && <p>재료를 불러오는 중입니다.</p>}
                {ingredients?.length === 0 && <p>등록된 재료가 없습니다.</p>}
                {ingredients?.length > 0 && (
                    <table>
                        <thead><tr><th>재료명</th><th>사용량</th>{recipe.member_id === ownerId && <th>관리</th>}</tr></thead>
                        <tbody>
                            {ingredients.map((ingredient) => (
                                <tr key={ingredient.recipe_ingredient_id}>
                                    <td>{foodNames.get(ingredient.food_id) ?? '음식명 조회 실패'}</td>
                                    <td>{ingredient.ingredient_amount_g} g</td>
                                    {recipe.member_id === ownerId && (
                                        <td>
                                            <a href={`/?page=recipe_ingredients&mode=update&recipe_id=${recipe.recipe_id}&recipe_ingredient_id=${ingredient.recipe_ingredient_id}`}>수정</a>{' '}
                                            <a href={`/?page=recipe_ingredients&mode=delete&recipe_id=${recipe.recipe_id}&recipe_ingredient_id=${ingredient.recipe_ingredient_id}`}>삭제</a>
                                        </td>
                                    )}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </section>
            <a href="/?page=recipes">레시피 목록으로</a>
        </section>
    )
}

export default RecipeDetail
