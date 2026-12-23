// 운동 루틴 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'

function ExerciseRoutineUpdate({routineId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState(null);
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true);
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false);
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        axios.get(`/api/exercise-routines/${routineId}`, {withCredentials: true}).then((r) => setForm({
            member_id: r.data.member_id,
            routine_name: r.data.routine_name,
            description: r.data.description ?? '',
            is_public: r.data.is_public ?? false
        })).catch(() => setError('운동 루틴을 불러오지 못했습니다.')).finally(() => setLoading(false))
    }, [routineId])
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
            await axios.put(`/api/exercise-routines/${routineId}`, {
                ...form,
                member_id: Number(form.member_id),
                description: form.description || null
            }, {withCredentials: true});
            window.location.href = `/?page=exercise_routines&routine_id=${routineId}`
        } catch (x) {
            const s = x.response?.status;
            setError(s === 400 ? '입력값을 확인해 주세요.' : s === 404 ? '루틴 또는 회원을 찾을 수 없습니다.' : s === 409 ? '운동 루틴을 수정할 수 없습니다.' : '수정 중 오류가 발생했습니다.')
        } finally {
            setSubmitting(false)
        }
    }
    if (loading) return <p>운동 루틴을 불러오는 중입니다.</p>;
    if (!form) return <p>{error}</p>
    return <section><h1>운동 루틴 수정</h1>{error && <p>{error}</p>}
        <form onSubmit={submit}><p><label>루틴명<input
            name="routine_name" value={form.routine_name} onChange={change} required/></label></p><p><label>설명<textarea
            name="description" value={form.description} onChange={change}/></label></p><p><label><input type="checkbox"
                                                                                                        name="is_public"
                                                                                                        checked={form.is_public}
                                                                                                        onChange={change}/>공개</label>
        </p>
            <button disabled={submitting || !form.member_id}>{submitting ? '수정 중...' : '수정'}</button>
            {' '}<a href={`/?page=exercise_routines&routine_id=${routineId}`}>취소</a></form>
    </section>
}

export default ExerciseRoutineUpdate
