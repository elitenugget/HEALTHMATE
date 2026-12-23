// 루틴 구성 운동 입력값을 받아 등록 요청을 보내고 성공 후 해당 화면으로 이동합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'
import {getExercises} from '../../../api/exerciseDiaryApi.js'

export function RoutineExercisePicker({exerciseId, onChange}) {
    // 조회한 운동 목록을 저장합니다.
    const [exercises, setExercises] = useState([])
    // 검색창에 입력한 검색어입니다.
    const [keyword, setKeyword] = useState('')
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()
        getExercises(request.signal).then(({data}) => setExercises(data)).catch(() => {
            if (!request.signal.aborted) setError('운동 목록을 불러오지 못했습니다.')
        })
        return () => request.abort()
    }, [])

    const search = keyword.trim().toLowerCase()
    const matches = exercises.filter((exercise) => exercise.exercise_name.toLowerCase().includes(search))
    const selected = exercises.find((exercise) => String(exercise.exercise_id) === String(exerciseId))

    // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
    return (
        <fieldset>
            <legend>운동 선택</legend>
            <label>운동명 검색<input type="search" value={keyword} onChange={(event) => setKeyword(event.target.value)}/></label>
            {error && <p role="alert">{error}</p>}
            <label>검색 결과
                <select name="exercise_id" value={exerciseId} onChange={onChange} required>
                    <option value="">운동을 선택하세요</option>
                    {selected && !matches.includes(selected) && <option value={selected.exercise_id}>{selected.exercise_name}</option>}
                    {matches.map((exercise) => <option key={exercise.exercise_id} value={exercise.exercise_id}>{exercise.exercise_name}</option>)}
                </select>
            </label>
        </fieldset>
    )
}

function ExerciseRoutineItemCreate({routineId}) {
    // 폼 입력값입니다. 각 입력창은 이 상태를 사용합니다.
    const [form, setForm] = useState({
        routine_id: routineId ?? '',
        exercise_id: '',
        display_order: '',
        target_sets: '',
        target_repetitions: '',
        target_duration_min: '',
        target_weight_kg: ''
    });
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('');
    // 저장 요청 중에는 중복 제출을 막는 상태입니다.
    const [submitting, setSubmitting] = useState(false)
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
            const {data} = await axios.post('/api/exercise-routine-items', body, {withCredentials: true});
            window.location.href = `/?page=exercise_routines&routine_id=${data.routine_id}`
        } catch (x) {
            const s = x.response?.status;
            setError(s === 400 ? '입력값을 확인해 주세요.' : s === 404 ? '루틴 또는 운동을 찾을 수 없습니다.' : s === 409 ? '같은 표시 순서가 이미 존재합니다.' : '등록 중 오류가 발생했습니다.')
        } finally {
            setSubmitting(false)
        }
    }
    return <section><h1>루틴 운동 등록</h1>{error && <p>{error}</p>}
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
                                      onChange={change}/></label></p><p><label>목표 시간(분)<input type="number"
                                                                                              name="target_duration_min"
                                                                                              min="1"
                                                                                              value={form.target_duration_min}
                                                                                              onChange={change}/></label>
            </p><p><label>목표 중량(kg)<input type="number" name="target_weight_kg" min="0" max="9999.99" step="0.01"
                                          value={form.target_weight_kg} onChange={change}/></label></p>
            <button disabled={submitting}>{submitting ? '등록 중...' : '등록'}</button>
            {' '}<a
                href={routineId ? `/?page=exercise_routines&routine_id=${routineId}` : '/?page=exercise_routines&section=exercise_routine_items'}>취소</a>
        </form>
    </section>
}

export default ExerciseRoutineItemCreate
