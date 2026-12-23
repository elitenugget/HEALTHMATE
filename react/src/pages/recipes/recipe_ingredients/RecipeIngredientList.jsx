// 레시피 재료 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function RecipeIngredientList() {
    const [recipeIngredients, setRecipeIngredients] = useState([])
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // API로 필요한 목록을 조회하고 화면 상태에 반영합니다.
        const fetchRecipeIngredients = async () => {
            try {
                const response = await axios.get('/api/recipe-ingredients', {withCredentials: true})
                setRecipeIngredients(response.data)
            } catch {
                setError('레시피 재료 목록을 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchRecipeIngredients()
    }, [])

    if (loading) return <p>레시피 재료 목록을 불러오는 중입니다.</p>
    if (error) return <p>{error}</p>

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>레시피 재료 목록</h1>
            <p><a href="/?page=recipe_ingredients&mode=create">레시피 재료 등록</a></p>
            {recipeIngredients.length === 0 ? (
                <p>등록된 레시피 재료가 없습니다.</p>
            ) : (
                <table>
                    <thead>
                    <tr>
                        <th>재료 번호</th>
                        <th>레시피 번호</th>
                        <th>음식 번호</th>
                        <th>사용량(g)</th>
                        <th>표시 순서</th>
                    </tr>
                    </thead>
                    <tbody>
                    {recipeIngredients.map((ingredient) => (
                        <tr key={ingredient.recipe_ingredient_id}>
                            <td><a
                                href={`/?page=recipe_ingredients&recipe_ingredient_id=${ingredient.recipe_ingredient_id}`}>{ingredient.recipe_ingredient_id}</a>
                            </td>
                            <td>{ingredient.recipe_id}</td>
                            <td>{ingredient.food_id}</td>
                            <td>{ingredient.ingredient_amount_g}</td>
                            <td>{ingredient.display_order}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
            <p><a href="/?page=recipes">레시피 목록으로</a></p>
        </section>
    )
}

export default RecipeIngredientList
