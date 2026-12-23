// 건강 목표 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import {useEffect, useState} from 'react'
import {getHealthGoalsByMember} from '../../api/healthGoalApi.js'
import {getLatestBodyMeasurement} from '../../api/bodyMeasurementApi.js'
import {getMealsByMember} from '../../api/mealDiaryApi.js'
import {getFoodsByDiary} from '../../api/mealDiaryFoodApi.js'
import {getExerciseDiaries} from '../../api/exerciseDiaryApi.js'

const goalTypes = { WEIGHT: '체중', CALORIE: '섭취 열량', PROTEIN: '단백질', EXERCISE: '운동' }
const goalStatuses = { ACTIVE: '진행 중', ACHIEVED: '완료', STOPPED: '중단' }

function inGoalPeriod(goal, date) {
  return date >= goal.start_date && (!goal.end_date || date <= goal.end_date)
}

function isNutritionGoal(goal) {
  return goal.goal_type === 'CALORIE' || goal.goal_type === 'PROTEIN'
}

function latestMeals(goal, meals) {
  const matching = meals.filter((meal) => inGoalPeriod(goal, meal.meal_date))
  const latestDate = matching.map((meal) => meal.meal_date).sort().at(-1)
  return matching.filter((meal) => meal.meal_date === latestDate)
}

function GoalRecord({goal, source, foods}) {
  if (!source) return <p>관련 기록을 불러오는 중입니다.</p>
  if (goal.goal_type === 'WEIGHT') {
    if (source.measurement.status === 'rejected') return <p>측정 기록을 불러오지 못했습니다.</p>
    const measurement = source.measurement.value.data
    if (measurement?.weight_kg == null) return <p>측정 기록 없음</p>
    return <p>최근 체중 {measurement.weight_kg} kg · {measurement.measured_date}</p>
  }
  if (goal.goal_type === 'EXERCISE') {
    if (source.exercise.status === 'rejected') return <p>운동 기록을 불러오지 못했습니다.</p>
    const exercise = source.exercise.value.data.filter((row) => inGoalPeriod(goal, row.exercise_date)).at(-1)
    if (!exercise) return <p>기간 내 운동 기록 없음</p>
    return <p>기간 내 최근 운동 · {exercise.exercise_date}{exercise.duration_min == null ? ' · 운동 시간 미입력' : ` · ${exercise.duration_min}분`}</p>
  }
  if (isNutritionGoal(goal)) {
    if (source.meals.status === 'rejected') return <p>식단 기록을 불러오지 못했습니다.</p>
    const meals = latestMeals(goal, source.meals.value.data)
    if (!meals.length) return <p>기간 내 식단 기록 없음</p>
    if (!foods) return <p>섭취 음식 기록을 불러오는 중입니다.</p>
    if (meals.some((meal) => foods.get(meal.meal_diary_id)?.status !== 'fulfilled')) {
      return <p>섭취 음식 기록을 모두 불러오지 못했습니다.</p>
    }
    const field = goal.goal_type === 'CALORIE' ? 'calories_kcal' : 'protein_g'
    const unit = goal.goal_type === 'CALORIE' ? 'kcal' : 'g'
    const values = meals.flatMap((meal) => foods.get(meal.meal_diary_id).value.data)
      .map((food) => food[field]).filter((value) => value != null)
    return <p>{meals[0].meal_date} · {values.length ? `음식별 기록 ${values.map((value) => `${value} ${unit}`).join(', ')}` : '섭취 영양값 기록 없음'}</p>
  }
  return null
}

function HealthGoalList({ownerId}) {
  const memberId = String(ownerId)
  const [goalStatus, setGoalStatus] = useState('')
  // 현재 조회 조건에 대한 조회 결과를 저장합니다.
  const [result, setResult] = useState(null)
  const [recordResult, setRecordResult] = useState(null)
  const [foodResult, setFoodResult] = useState(null)
  const validMember = Number.isSafeInteger(Number(memberId)) && Number(memberId) > 0

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!validMember) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    getHealthGoalsByMember(memberId, goalStatus, request.signal).then(({data}) => {
      if (!request.signal.aborted) setResult({memberId, goalStatus, records: data})
    }).catch((error) => {
      if (request.signal.aborted) return
      const message = error.response?.status === 404 ? '회원을 찾을 수 없습니다.' : '건강 목표 목록을 불러오지 못했습니다.'
      setResult({memberId, goalStatus, error: message})
    })
    return () => request.abort()
  }, [validMember, memberId, goalStatus])

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!validMember) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    const {signal} = request
    Promise.allSettled([
      getLatestBodyMeasurement(memberId, signal),
      getMealsByMember(memberId, undefined, signal),
      getExerciseDiaries(memberId, undefined, signal),
    ]).then(([measurement, meals, exercise]) => {
      if (!signal.aborted) setRecordResult({memberId, measurement, meals, exercise})
    })
    return () => request.abort()
  }, [validMember, memberId])

  const current = result?.memberId === memberId && result.goalStatus === goalStatus ? result : null
  const records = current?.records
  const source = recordResult?.memberId === memberId ? recordResult : null

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!records || source?.meals.status !== 'fulfilled') return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    const mealIds = new Set()
    for (const goal of records) {
      if (!isNutritionGoal(goal)) continue
      for (const meal of latestMeals(goal, source.meals.value.data)) mealIds.add(meal.meal_diary_id)
    }
    const ids = [...mealIds]
    Promise.allSettled(ids.map((id) => getFoodsByDiary(id, memberId, request.signal))).then((responses) => {
      if (!request.signal.aborted) setFoodResult({records, source, foods: new Map(ids.map((id, index) => [id, responses[index]]))})
    })
    return () => request.abort()
  }, [memberId, records, source])

  const foods = foodResult?.records === records && foodResult?.source === source ? foodResult.foods : null

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>건강 목표</h1>
      <p><a href={`/?page=health_goals&mode=create&member_id=${encodeURIComponent(memberId)}`}>목표 추가</a></p>
      <div className="food-toolbar">
        <label>목표 상태
          <select value={goalStatus} onChange={(event) => setGoalStatus(event.target.value)}>
            <option value="">전체</option>
            {Object.entries(goalStatuses).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
          </select>
        </label>
      </div>
      {validMember && !current && <p role="status">기록을 불러오는 중입니다.</p>}
      {current?.error && <p role="alert">{current.error}</p>}
      {!validMember && <p>로그인 상태를 확인해 주세요.</p>}
      {records?.length === 0 && <p>표시할 기록이 없습니다.</p>}
      <div className="food-card-grid">
        {records && [...records.filter((record) => record.goal_status === 'ACTIVE'),
          ...records.filter((record) => record.goal_status !== 'ACTIVE')].map((record) => (
          <article className="food-card" key={record.goal_id}>
            <strong>{goalTypes[record.goal_type] ?? record.goal_type}</strong><p>목표 {record.target_value} {record.target_unit} · {goalStatuses[record.goal_status] ?? record.goal_status}</p><p>{record.start_date} ~ {record.end_date ?? '종료일 미설정'}</p>
            <GoalRecord goal={record} source={source} foods={foods} />
            <a href={`/?page=health_goals&goal_id=${record.goal_id}`}>자세히 보기</a>
            <a href={`/?page=health_goals&mode=update&goal_id=${record.goal_id}`}>목표 수정</a>
          </article>
        ))}
      </div>
    </section>
  )
}

export default HealthGoalList
