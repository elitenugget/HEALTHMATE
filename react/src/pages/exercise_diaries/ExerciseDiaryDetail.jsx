// 운동 기록 기록 한 건을 조회해 상세 정보와 관리 버튼을 표시합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'

import { getSetsByDiary } from '../../api/exerciseSetRecordApi.js'

// 세트 화면에서 연결된 운동 기록과 운동명을 조회합니다.
export function ExerciseSetContext({ exerciseDiaryId }) {
  const [name, setName] = useState('')
  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!exerciseDiaryId) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    const options = { withCredentials: true, signal: request.signal }
    axios.get('/api/exercise-diaries/' + exerciseDiaryId, options)
      .then(({ data }) => axios.get('/api/exercises/' + data.exercise_id, options))
      .then(({ data }) => setName(data.exercise_name))
      .catch(() => {
        if (!request.signal.aborted) setName('운동명을 불러오지 못했습니다.')
      })
    return () => request.abort()
  }, [exerciseDiaryId])

  if (!exerciseDiaryId) return null
  return <p>운동: {name || '운동명을 불러오는 중입니다.'}</p>
}

// 운동 기록에 연결된 세트들을 표시하고 editable 조건에 따라 관리 링크를 표시합니다.
export function ExerciseSets({ sets, editable = false }) {
  if (sets === null) return <p role="alert">세트 기록을 불러오지 못했습니다.</p>
  if (sets.length === 0) return <p>등록된 세트가 없습니다.</p>

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <ul>
      {sets.map((set) => (
        <li key={set.exercise_set_record_id}>
          {set.set_number}세트 · {set.repetitions}회
          {set.weight_kg != null && ' · ' + set.weight_kg + ' kg'}
          {set.rest_seconds != null && ' · 휴식 ' + set.rest_seconds + '초'}
          {editable && (
            <>
              {' '}<a href={'/?page=exercise_diaries&section=exercise_set_records&mode=update&exercise_set_record_id=' + set.exercise_set_record_id}>수정</a>
              {' '}<a href={'/?page=exercise_diaries&section=exercise_set_records&mode=delete&exercise_set_record_id=' + set.exercise_set_record_id}>삭제</a>
            </>
          )}
        </li>
      ))}
    </ul>
  )
}

function ExerciseDiaryDetail({ exerciseDiaryId }) {
  // 조회한 운동 기록을 저장합니다.
  const [exerciseDiary, setExerciseDiary] = useState(null)
  // 조회한 운동 종류 정보를 저장합니다.
  const [exercise, setExercise] = useState(null)
  // 조회한 운동 세트 목록을 저장합니다.
  const [sets, setSets] = useState(undefined)
  // 데이터 조회 중인지 나타냅니다.
  const [loading, setLoading] = useState(true)
  // 요청 실패 또는 입력 오류 안내 문구를 저장합니다.
  const [error, setError] = useState('')

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    // API로 필요한 데이터을 조회하고 화면 상태에 반영합니다.
    const fetchExerciseDiary = async () => {
      try {
        const response = await axios.get(
          `/api/exercise-diaries/${exerciseDiaryId}`,
          { withCredentials: true },
        )
        setExerciseDiary(response.data)
      } catch (requestError) {
        if (requestError.response?.status === 404) {
          setError('해당 운동 기록을 찾을 수 없습니다.')
        } else {
          setError('운동 기록 상세 정보를 불러오지 못했습니다.')
        }
      } finally {
        setLoading(false)
      }
    }

    fetchExerciseDiary()
  }, [exerciseDiaryId])

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!exerciseDiary) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    axios.get('/api/exercises/' + exerciseDiary.exercise_id, {
      withCredentials: true, signal: request.signal,
    }).then(({ data }) => setExercise(data)).catch(() => {
      if (!request.signal.aborted) setExercise(null)
    })
    getSetsByDiary(exerciseDiary.exercise_diary_id, request.signal)
      .then(({ data }) => setSets(data))
      .catch(() => {
        if (!request.signal.aborted) setSets(null)
      })
    return () => request.abort()
  }, [exerciseDiary])

  if (loading) {
    return <p>운동 기록 상세 정보를 불러오는 중입니다.</p>
  }

  if (error) {
    return <p>{error}</p>
  }

  if (!exerciseDiary) {
    return null
  }

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>운동 기록 상세</h1>
      <dl>
        <dt>기록 번호</dt>
        <dd>{exerciseDiary.exercise_diary_id}</dd>
        <dt>운동명</dt>
        <dd>{exercise?.exercise_name ?? '운동명 확인 중 또는 조회 불가'}</dd>
        {exercise?.exercise_category && <><dt>운동 분류</dt><dd>{exercise.exercise_category}</dd></>}
        <dt>운동 날짜</dt>
        <dd>{exerciseDiary.exercise_date}</dd>
        <dt>시작 시각</dt>
        <dd>{exerciseDiary.start_time ?? '-'}</dd>
        <dt>운동 시간(분)</dt>
        <dd>{exerciseDiary.duration_min}</dd>
        <dt>소모 열량(kcal)</dt>
        <dd>{exerciseDiary.burned_calories_kcal ?? '-'}</dd>
        <dt>강도</dt>
        <dd>{exerciseDiary.intensity ?? '-'}</dd>
        <dt>메모</dt>
        <dd>{exerciseDiary.memo ?? '-'}</dd>
        <dt>생성 시각</dt>
        <dd>{exerciseDiary.created_at}</dd>
        <dt>수정 시각</dt>
        <dd>{exerciseDiary.updated_at}</dd>
      </dl>
      <h2>세트 기록</h2>
      {sets === undefined ? <p role="status">세트 기록을 불러오는 중입니다.</p> : <ExerciseSets sets={sets} editable />}
      <p><a href={'/?page=exercise_diaries&section=exercise_set_records&mode=create&exercise_diary_id=' + exerciseDiary.exercise_diary_id}>+ 세트 추가</a></p>
      <p>
        <a href={`/?page=exercise_diaries&mode=update&exercise_diary_id=${exerciseDiary.exercise_diary_id}`}>
          수정
        </a>
        {' | '}
        <a href={`/?page=exercise_diaries&mode=delete&exercise_diary_id=${exerciseDiary.exercise_diary_id}`}>
          삭제
        </a>
        {' | '}
        <a href={`/?page=exercise_diaries&member_id=${exerciseDiary.member_id}&exercise_date=${exerciseDiary.exercise_date}`}>목록으로</a>
      </p>
    </section>
  )
}

export default ExerciseDiaryDetail
