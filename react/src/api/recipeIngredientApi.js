// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 레시피 번호에 해당하는 재료 목록을 서버에서 받아 반환합니다.
export async function getRecipeIngredients(recipeId, signal) {
    const {data} = await axios.get(`/api/recipe-ingredients/by-recipe/${recipeId}`, {withCredentials: true, signal})
    return data
}
