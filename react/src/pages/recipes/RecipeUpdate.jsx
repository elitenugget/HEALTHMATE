// 레시피 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function RecipeUpdate({recipeId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({
        member_id: '', recipe_name: '', description: '', total_serving_count: '', is_public: false,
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
        const fetchRecipe = async () => {
            try {
                const response = await axios.get(`/api/recipes/${recipeId}`, {withCredentials: true})
                setForm({
                    member_id: response.data.member_id,
                    recipe_name: response.data.recipe_name,
                    description: response.data.description || '',
                    total_serving_count: response.data.total_serving_count,
                    is_public: response.data.is_public,
                })
            } catch {
                setError('레시피 정보를 불러오지 못했습니다.')
            } finally {
                setLoading(false)
            }
        }
        fetchRecipe()
    }, [recipeId])

    // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
    const handleChange = (event) => {
        const {name, value, type, checked} = event.target
        setForm((previous) => ({...previous, [name]: type === 'checkbox' ? checked : value}))
    }

    // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')
        setSubmitting(true)
        try {
            await axios.put(`/api/recipes/${recipeId}`, {
                member_id: Number(form.member_id),
                recipe_name: form.recipe_name,
                description: form.description || null,
                total_serving_count: Number(form.total_serving_count),
                is_public: form.is_public,
            }, {withCredentials: true})
            window.location.href = `/?page=recipes&recipe_id=${recipeId}`
        } catch {
            setError('레시피를 수정하지 못했습니다.')
        } finally {
            setSubmitting(false)
        }
    }

    if (loading) return <p>레시피 정보를 불러오는 중입니다.</p>

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>레시피 수정</h1>
            {error && <p>{error}</p>}
            <form onSubmit={handleSubmit}>
                <p><label>레시피명 <input type="text" name="recipe_name" maxLength="150" required value={form.recipe_name}
                                      onChange={handleChange}/></label></p>
                <p><label>설명 <textarea name="description" maxLength="1000" value={form.description}
                                       onChange={handleChange}/></label></p>
                <p><label>총 제공량 <input type="number" name="total_serving_count" min="0.01" max="9999.99" step="0.01"
                                       required value={form.total_serving_count} onChange={handleChange}/></label></p>
                <p><label>공개 <input type="checkbox" name="is_public" checked={form.is_public} onChange={handleChange}/></label>
                </p>
                <button type="submit" disabled={submitting || !form.member_id}>{submitting ? '수정 중...' : '수정'}</button>
            </form>
            <p><a href={`/?page=recipes&recipe_id=${recipeId}`}>상세 화면으로</a></p>
        </section>
    )
}

export default RecipeUpdate
