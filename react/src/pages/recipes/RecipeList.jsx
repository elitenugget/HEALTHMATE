// 레시피 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import { CatalogSearch } from '../foods/FoodList.jsx'

function RecipeList({ownerId}) {
  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
        <section>
            <h1>레시피 목록</h1>
            <CatalogSearch ownerId={ownerId} endpoint="/api/recipes/search" searchLabel="레시피명 검색"
                afterSearchForm={(memberId) => <p><a href={`/?page=recipes&mode=create&member_id=${encodeURIComponent(memberId)}`}>레시피 등록</a></p>}>
        {(recipes) => (
        <table>
                    <thead>
                    <tr>
                        <th>레시피 번호</th>
                        <th>레시피명</th>
                        <th>설명</th>
                        <th>총 제공량</th>
                        <th>공개 여부</th>
                    </tr>
                    </thead>
                    <tbody>
                    {recipes.map((recipe) => (
                        <tr key={recipe.recipe_id}>
                            <td><a href={`/?page=recipes&recipe_id=${recipe.recipe_id}`}>{recipe.recipe_id}</a></td>
                            <td>{recipe.recipe_name}</td>
                            <td>{recipe.description || '-'}</td>
                            <td>{recipe.total_serving_count}</td>
                            <td>{recipe.is_public ? '공개' : '비공개'}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
        )}
      </CatalogSearch>
        </section>
    )
}

export default RecipeList
