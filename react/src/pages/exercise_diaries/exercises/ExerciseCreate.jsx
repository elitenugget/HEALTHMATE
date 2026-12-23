// 운동 종류 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import { useState } from 'react'

function ExerciseCreate({ownerId}) {
  // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
  const [form, setForm] = useState({
    exercise_name: '',
    exercise_category: 'CARDIO',
    met_value: '',
    default_duration_min: '',
    description: '',
    is_public: true,
    created_by_member_id: String(ownerId),
  })
  // 저장 요청 중에는 중복 제출을 막는 상태입니다.
  const [submitting, setSubmitting] = useState(false)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 입력창의 name과 value를 사용해 해당 폼 상태만 갱신합니다.
  const handleChange = (event) => {
    const { name, value, type, checked } = event.target
    setForm((previousForm) => ({
      ...previousForm,
      [name]: type === 'checkbox' ? checked : value,
    }))
  }

  // 폼의 기본 제출 동작을 처리하고 입력값을 API 요청 형식으로 전달합니다.
  const handleSubmit = async (event) => {
    event.preventDefault()
    setSubmitting(true)
    setError('')

    // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
    const requestBody = {
      ...form,
      met_value: form.met_value === '' ? null : Number(form.met_value),
      default_duration_min: form.default_duration_min === ''
        ? null
        : Number(form.default_duration_min),
      description: form.description === '' ? null : form.description,
      created_by_member_id: form.created_by_member_id === ''
        ? null
        : Number(form.created_by_member_id),
    }

    try {
      const response = await axios.post('/api/exercises', requestBody, {
        withCredentials: true,
      })
      window.location.href = `/?page=exercise_diaries&section=exercises&exercise_id=${response.data.exercise_id}`
    } catch (requestError) {
      if (requestError.response?.status === 400) {
        setError('입력한 운동 종류 정보를 확인해 주세요.')
      } else if (requestError.response?.status === 404) {
        setError('작성 회원을 찾을 수 없습니다.')
      } else if (requestError.response?.status === 409) {
        setError('운동 종류 정보를 등록할 수 없습니다.')
      } else {
        setError('운동 종류 등록 중 오류가 발생했습니다.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 종류 등록</h1>
      {error && <p>{error}</p>}
      <form onSubmit={handleSubmit}>
        <p>
          <label>
            운동명
            <input
              name="exercise_name"
              value={form.exercise_name}
              onChange={handleChange}
              required
            />
          </label>
        </p>
        <p>
          <label>
            분류
            <select
              name="exercise_category"
              value={form.exercise_category}
              onChange={handleChange}
            >
              <option value="CARDIO">유산소</option>
              <option value="STRENGTH">근력</option>
              <option value="FLEXIBILITY">유연성</option>
            </select>
          </label>
        </p>
        <p>
          <label>
            MET
            <input
              type="number"
              name="met_value"
              min="0"
              max="999.99"
              step="0.01"
              value={form.met_value}
              onChange={handleChange}
            />
          </label>
        </p>
        <p>
          <label>
            기본 운동 시간(분)
            <input
              type="number"
              name="default_duration_min"
              min="1"
              value={form.default_duration_min}
              onChange={handleChange}
            />
          </label>
        </p>
        <p>
          <label>
            설명
            <textarea
              name="description"
              value={form.description}
              onChange={handleChange}
            />
          </label>
        </p>
        <p>
          <label>
            <input
              type="checkbox"
              name="is_public"
              checked={form.is_public}
              onChange={handleChange}
            />
            공개
          </label>
        </p>
        
        <button type="submit" disabled={submitting}>
          {submitting ? '등록 중...' : '등록'}
        </button>
        {' '}
        <a href="/?page=exercise_diaries&section=exercises">취소</a>
      </form>
    </section>
  )
}

export default ExerciseCreate
