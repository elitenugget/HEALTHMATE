// 운동 루틴 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useState} from 'react'

function ExerciseRoutineCreate({ownerId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({member_id: String(ownerId), routine_name: '', description: '', is_public: false});

    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('');
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
    // 입력창 값이 바뀌면 폼의 해당 값만 수정합니다.
    const change = (e) => setForm({
        ...form,
        [e.target.name]: e.target.type === 'checkbox' ? e.target.checked : e.target.value
    })
    // 폼 제출 시 입력값을 정리하여 API 요청을 보냅니다.
    const submit = async (e) => {
        e.preventDefault();
        setSubmitting(true);
        setError('');
        try {
            const r = await axios.post('/api/exercise-routines', {
                ...form,
                member_id: Number(form.member_id),
                description: form.description || null
            }, {withCredentials: true});
            window.location.href = `/?page=exercise_routines&routine_id=${r.data.routine_id}`
        } catch (x) {
            const s = x.response?.status;
            setError(s === 400 ? '입력값을 확인해 주세요.' : s === 404 ? '회원을 찾을 수 없습니다.' : s === 409 ? '운동 루틴을 등록할 수 없습니다.' : '등록 중 오류가 발생했습니다.')
        } finally {
            setSubmitting(false)
        }
    }
    return <section><h1>운동 루틴 등록</h1>{error && <p>{error}</p>}
        <form onSubmit={submit}><p><label>루틴명<input
            name="routine_name" value={form.routine_name} onChange={change} required/></label></p><p><label>설명<textarea
            name="description" value={form.description} onChange={change}/></label></p><p><label><input type="checkbox"
                                                                                                        name="is_public"
                                                                                                        checked={form.is_public}
                                                                                                        onChange={change}/>공개</label>
        </p>
            <button disabled={submitting}>{submitting ? '등록 중...' : '등록'}</button>
            {' '}<a href={`/?page=exercise_routines&member_id=${encodeURIComponent(form.member_id)}`}>취소</a></form>
    </section>
}

export default ExerciseRoutineCreate
