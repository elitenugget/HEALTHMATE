// 레시피 재료 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function RecipeIngredientDetail({recipeIngredientId}) {
    const [recipeIngredient, setRecipeIngredient] = useState(null)
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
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
                setRecipeIngredient(response.data)
            } catch {
                setError('레시피 재료 상세 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchRecipeIngredient()
    }, [recipeIngredientId])

    if (loading) return <p>레시피 재료 상세 정보를 불러오는 중입니다.</p>
    if (error) return <p>{error}</p>
    if (!recipeIngredient) return <p>레시피 재료가 없습니다.</p>

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>레시피 재료 상세 정보</h1>
            <dl>
                <dt>재료 번호</dt>
                <dd>{recipeIngredient.recipe_ingredient_id}</dd>
                <dt>레시피 번호</dt>
                <dd>{recipeIngredient.recipe_id}</dd>
                <dt>음식 번호</dt>
                <dd>{recipeIngredient.food_id}</dd>
                <dt>사용량(g)</dt>
                <dd>{recipeIngredient.ingredient_amount_g}</dd>
                <dt>표시 순서</dt>
                <dd>{recipeIngredient.display_order}</dd>
            </dl>
            <p><a
                href={`/?page=recipe_ingredients&mode=update&recipe_ingredient_id=${recipeIngredient.recipe_ingredient_id}`}>수정</a>
            </p>
            <p><a
                href={`/?page=recipe_ingredients&mode=delete&recipe_ingredient_id=${recipeIngredient.recipe_ingredient_id}`}>삭제</a>
            </p>
            <a href="/?page=recipe_ingredients">레시피 재료 목록으로</a>
        </section>
    )
}

export default RecipeIngredientDetail
