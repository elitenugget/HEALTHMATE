// 운동 루틴 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import {useEffect, useState} from 'react'
import {getExerciseRoutineItems} from '../../api/exerciseRoutineItemApi.js'

function ExerciseRoutineDetail({routineId, ownerId}) {
    // 조회한 운동 루틴 정보를 저장합니다.
    const [routine, setRoutine] = useState(null);
    // 데이터 조회 중인지 나타냅니다.
    const [loading, setLoading] = useState(true);
    // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
    const [error, setError] = useState('')
    // 조회한 구성 항목 목록을 저장합니다.
    const [items, setItems] = useState(null)
    const [exerciseNames, setExerciseNames] = useState(new Map())
    const [itemsError, setItemsError] = useState('')
    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        axios.get(`/api/exercise-routines/${routineId}`, {withCredentials: true}).then((r) => setRoutine(r.data)).catch((e) => setError(e.response?.status === 404 ? '해당 운동 루틴을 찾을 수 없습니다.' : '운동 루틴을 불러오지 못했습니다.')).finally(() => setLoading(false))
    }, [routineId])

    // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
    useEffect(() => {
        // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
        const request = new AbortController()
        const options = {withCredentials: true, signal: request.signal}
        // 선택한 조회 조건의 데이터를 가져와 상태를 갱신합니다.
        async function loadItems() {
            try {
                const rows = await getExerciseRoutineItems(routineId, request.signal)
                const exerciseIds = [...new Set(rows.map((item) => item.exercise_id))]
                const results = await Promise.allSettled(
                    exerciseIds.map((id) => axios.get(`/api/exercises/${id}`, options)),
                )
                if (request.signal.aborted) return

                const names = new Map()
                results.forEach((result, index) => {
                    if (result.status === 'fulfilled') {
                        names.set(exerciseIds[index], result.value.data.exercise_name)
                    }
                })
                setExerciseNames(names)
                setItems(rows)
            } catch {
                if (!request.signal.aborted) setItemsError('구성 운동을 불러오지 못했습니다.')
            }
        }
        loadItems()
        return () => request.abort()
    }, [routineId])
    if (loading) return <p>운동 루틴을 불러오는 중입니다.</p>
    if (error) return <p>{error}</p>
    if (!routine) return null
    const itemsUrl = `/?page=exercise_routines&section=exercise_routine_items&routine_id=${routineId}`

    return <section><h1>{routine.routine_name}</h1>
        <dl>
            <dt>설명</dt>
            <dd>{routine.description ?? '-'}</dd>
            <dt>공개 여부</dt>
            <dd>{routine.is_public ? '공개' : '비공개'}</dd>
        </dl>
        <p>{routine.member_id === ownerId && <a href={`/?page=exercise_routines&mode=update&routine_id=${routineId}`}>수정</a>}{' | '}{routine.member_id === ownerId && <a
            href={`/?page=exercise_routines&mode=delete&routine_id=${routineId}`}>삭제</a>}</p>
        <section>
            <h2>구성 운동</h2>
            <p>{routine.member_id === ownerId && <a href={`${itemsUrl}&mode=create`}>운동 추가</a>}</p>
            {itemsError && <p role="alert">{itemsError}</p>}
            {!itemsError && items === null && <p>구성 운동을 불러오는 중입니다.</p>}
            {items?.length === 0 && <p>등록된 운동이 없습니다.</p>}
            {items?.length > 0 && (
                <table>
                    <thead><tr>
                        <th>순서</th><th>운동명</th><th>세트 수</th><th>반복 횟수</th>
                        <th>시간(분)</th><th>중량(kg)</th>{routine.member_id === ownerId && <th>관리</th>}
                    </tr></thead>
                    <tbody>
                        {items.map((item) => (
                            <tr key={item.routine_item_id}>
                                <td>{item.display_order}</td>
                                <td>{exerciseNames.get(item.exercise_id) ?? '운동명 조회 실패'}</td>
                                <td>{item.target_sets ?? '-'}</td>
                                <td>{item.target_repetitions ?? '-'}</td>
                                <td>{item.target_duration_min ?? '-'}</td>
                                <td>{item.target_weight_kg ?? '-'}</td>
                                {routine.member_id === ownerId && (
                                    <td>
                                        <a href={`${itemsUrl}&mode=update&routine_item_id=${item.routine_item_id}`}>수정</a>{' '}
                                        <a href={`${itemsUrl}&mode=delete&routine_item_id=${item.routine_item_id}`}>삭제</a>
                                    </td>
                                )}
                            </tr>
                        ))}
                    </tbody>
                </table>
            )}
        </section>
        <p><a href="/?page=exercise_routines">목록으로</a></p>
    </section>
}

export default ExerciseRoutineDetail
