// 기존 HEALTHMATE 서버 API에 요청을 보내는 Axios 함수 모음입니다.
import axios from 'axios'

// 즐겨찾기 조건을 포함한 개인 음식 검색 API를 호출하고, 음식 번호로 실제 음식 정보를 가져옵니다.
export async function searchMemberFoods({ favoritesOnly, ...params }, signal) {
    const options = { withCredentials: true, signal }
    const endpoint = favoritesOnly ? '/api/member-foods/favorites' : '/api/member-foods/search'
    const { data } = await axios.get(endpoint, { ...options, params })
    const content = await Promise.all(data.content.map(async (entry) => {
        try {
            const { data: food } = await axios.get('/api/foods/' + entry.food_id, options)
            return { ...entry, food_name: food.food_name, food }
        } catch (error) {
            if (signal?.aborted) throw error
            return { ...entry, food_name: '음식명 조회 실패' }
        }
    }))
    return { ...data, content }
}

// 음식 검색 결과와 회원의 즐겨찾기 번호를 결합해 카드에 필요한 상태를 반환합니다.
export async function searchFoodsWithFavorites({ favoritesOnly, ...params }, signal) {
    if (favoritesOnly) {
        const data = await searchMemberFoods({ ...params, favoritesOnly }, signal)
        return {
            ...data,
            content: data.content.map((entry) => ({
                ...entry.food, food_id: entry.food_id, food_name: entry.food_name, is_favorite: true,
            })),
        }
    }
    const options = { withCredentials: true, signal }
    const [search, favorites] = await Promise.all([
        axios.get('/api/foods/search', { ...options, params }),
        axios.get('/api/member-foods/favorite-food-ids', { ...options, params: { member_id: params.member_id } }),
    ])
    const ids = new Set(favorites.data)
    return {
        ...search.data,
        content: search.data.content.map((food) => ({ ...food, is_favorite: ids.has(food.food_id) })),
    }
}

// 선택된 음식의 즐겨찾기 등록 또는 해제 API를 호출합니다.
export function setFoodFavorite(memberId, foodId, favorite) {
    const url = '/api/member-foods/favorites/' + foodId
    const options = { withCredentials: true, params: { member_id: memberId } }
    return favorite ? axios.put(url, null, options) : axios.delete(url, options)
}
