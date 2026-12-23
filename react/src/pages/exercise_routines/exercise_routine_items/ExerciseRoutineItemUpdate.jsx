// 루틴 구성 운동 기존 기록을 불러온 뒤 수정한 입력값을 저장합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'
import {RoutineExercisePicker} from './ExerciseRoutineItemCreate.jsx'

function ExerciseRoutineItemUpdate({itemId, routineId}) {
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
        axios.get(`/api/exercise-routine-items/${itemId}`, {withCredentials: true}).then((r) => setForm({
            routine_id: r.data.routine_id,
            exercise_id: r.data.exercise_id,
            display_order: r.data.display_order,
            target_sets: r.data.target_sets ?? '',
            target_repetitions: r.data.target_repetitions ?? '',
            target_duration_min: r.data.target_duration_min ?? '',
            target_weight_kg: r.data.target_weight_kg ?? ''
        })).catch(() => setError('루틴 구성을 불러오지 못했습니다.')).finally(() => setLoading(false))
    }, [itemId])
    // 입력창 값이 바뀌면 폼의 해당 값만 수정합니다.
    const change = (e) => setForm({...form, [e.target.name]: e.target.value})
    // 폼 제출 시 입력값을 정리하여 API 요청을 보냅니다.
    const submit = async (e) => {
        e.preventDefault();
        setSubmitting(true);
        setError('');
        // 서버 DTO가 받는 snake_case 키에 맞춰 전송할 값을 구성합니다.
        const body = {
            routine_id: Number(form.routine_id),
            exercise_id: Number(form.exercise_id),
            display_order: Number(form.display_order),
            target_sets: form.target_sets === '' ? null : Number(form.target_sets),
            target_repetitions: form.target_repetitions === '' ? null : Number(form.target_repetitions),
            target_duration_min: form.target_duration_min === '' ? null : Number(form.target_duration_min),
            target_weight_kg: form.target_weight_kg === '' ? null : Number(form.target_weight_kg)
        };
        try {
            const {data} = await axios.put(`/api/exercise-routine-items/${itemId}`, body, {withCredentials: true});
            window.location.href = `/?page=exercise_routines&routine_id=${data.routine_id}`
        } catch (x) {
            const s = x.response?.status;
            setError(s === 400 ? '입력값을 확인해 주세요.' : s === 404 ? '구성, 루틴 또는 운동을 찾을 수 없습니다.' : s === 409 ? '같은 표시 순서가 이미 존재합니다.' : '수정 중 오류가 발생했습니다.')
        } finally {
            setSubmitting(false)
        }
    }
    if (loading) return <p>루틴 구성을 불러오는 중입니다.</p>;
    if (!form) return <p>{error}</p>
    return <section><h1>루틴 운동 수정</h1>{error && <p>{error}</p>}
        <form onSubmit={submit}>
            {!routineId && <p><label>루틴 번호<input type="number" name="routine_id" min="1" value={form.routine_id}
                                                   onChange={change} required/></label></p>}
            <RoutineExercisePicker exerciseId={form.exercise_id} onChange={change}/>
            <p><label>표시 순서<input type="number" name="display_order" min="1" value={form.display_order}
                                  onChange={change} required/></label></p><p><label>목표 세트<input type="number"
                                                                                                name="target_sets"
                                                                                                min="1"
                                                                                                value={form.target_sets}
                                                                                                onChange={change}/></label>
            </p><p><label>목표 반복<input type="number" name="target_repetitions" min="1" value={form.target_repetitions}
                                      onChange={change}/></label></p><p><label>목표 시간<input type="number"
                                                                                           name="target_duration_min"
                                                                                           min="1"
                                                                                           value={form.target_duration_min}
                                                                                           onChange={change}/></label>
            </p><p><label>목표 중량<input type="number" name="target_weight_kg" min="0" max="9999.99" step="0.01"
                                      value={form.target_weight_kg} onChange={change}/></label></p>
            <button disabled={submitting}>{submitting ? '수정 중...' : '수정'}</button>
            {' '}<a href={`/?page=exercise_routines&routine_id=${form.routine_id}`}>취소</a>
        </form>
    </section>
}

export default ExerciseRoutineItemUpdate
