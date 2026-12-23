// 레시피 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useState} from 'react'

function RecipeCreate({ownerId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({
        member_id: String(ownerId), recipe_name: '', description: '', total_serving_count: '1', is_public: false,
    })

    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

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
            const response = await axios.post('/api/recipes', {
                member_id: Number(form.member_id),
                recipe_name: form.recipe_name,
                description: form.description || null,
                total_serving_count: Number(form.total_serving_count),
                is_public: form.is_public,
            }, {withCredentials: true})
            window.location.href = `/?page=recipes&recipe_id=${response.data.recipe_id}`
        } catch {
            setError('레시피를 등록하지 못했습니다.')
        } finally {
            setSubmitting(false)
        }
    }

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <section>
            <h1>레시피 등록</h1>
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
                <button type="submit" disabled={submitting}>{submitting ? '등록 중...' : '등록'}</button>
            </form>
            <p><a href={`/?page=recipes&member_id=${encodeURIComponent(form.member_id)}`}>레시피 목록으로</a></p>
        </section>
    )
}

export default RecipeCreate
