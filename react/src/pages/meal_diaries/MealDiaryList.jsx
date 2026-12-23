// 식단 기록 목록을 불러와 표시하고 필요한 상세·등록 화면을 연결합니다.
import axios from 'axios'
import { useEffect, useState } from 'react'
import { getMealsByMember } from '../../api/mealDiaryApi.js'
import { getFoodsByDiary } from '../../api/mealDiaryFoodApi.js'

const mealTypes = { BREAKFAST: '아침', LUNCH: '점심', DINNER: '저녁', SNACK: '간식' }

function MealDiaryList({ownerId}) {
  // 현재 주소의 쿼리 문자열에서 화면 모드나 조회할 기록 번호를 읽습니다.
  const params = new URLSearchParams(window.location.search)
  const memberId = String(ownerId)
  // 현재 선택한 조회 날짜입니다.
  const [date, setDate] = useState(() => params.get('meal_date') || new Date().toLocaleDateString('sv-SE'))
  // 현재 조회 조건에 대한 조회 결과를 저장합니다.
  const [result, setResult] = useState(null)
  const validMemberId = /^[1-9][0-9]*$/.test(memberId)

  // 현재 조회 날짜에 일수를 더하거나 빼서 이전·다음 날짜로 이동합니다.
  function moveDate(days) {
    const next = new Date(date + 'T12:00:00')
    next.setDate(next.getDate() + days)
    setDate(next.toLocaleDateString('sv-SE'))
  }

  // 컴포넌트 진입 또는 의존값 변경 시 필요한 데이터 조회와 상태 갱신을 실행합니다.
  useEffect(() => {
    if (!validMemberId || !date) return
    // 화면 이동이나 조건 변경 시 이전 요청을 취소하기 위해 사용합니다.
    const request = new AbortController()
    // 선택한 조회 조건의 데이터를 가져와 상태를 갱신합니다.
    async function loadMeals() {
      try {
        const { data: meals } = await getMealsByMember(memberId, date, request.signal)
        // 각 식단 번호로 연결된 음식 기록을 조회해 식단 목록과 묶습니다.
        const mealsWithFoods = await Promise.all(meals.map(async (meal) => {
          const { data: foods } = await getFoodsByDiary(meal.meal_diary_id, memberId, request.signal)
          return { ...meal, foods }
        }))
        // 같은 음식 번호는 한 번만 조회하도록 중복 번호를 제거합니다.
        const foodIds = new Set(mealsWithFoods.flatMap((meal) => meal.foods.map((food) => food.food_id)))
        const names = await Promise.all([...foodIds].map(async (foodId) => {
          try {
            const { data } = await axios.get('/api/foods/' + foodId, {
              withCredentials: true,
              signal: request.signal,
            })
            return [foodId, data.food_name]
          } catch {
            return [foodId, '음식명 확인 불가']
          }
        }))
        if (!request.signal.aborted) {
          setResult({ memberId, date, meals: mealsWithFoods, names: Object.fromEntries(names) })
        }
      } catch (error) {
        if (!request.signal.aborted) {
          const message = error.response?.status === 404
            ? '회원 또는 식단 기록을 찾을 수 없습니다.'
            : '식단 기록을 불러오지 못했습니다.'
          setResult({ memberId, date, message })
        }
      }
    }
    loadMeals()
    return () => request.abort()
  }, [memberId, date, validMemberId])

  const current = result?.memberId === memberId && result?.date === date ? result : null

  // 위 상태와 처리 함수를 사용하여 화면 요소를 렌더링합니다.
  return (
    <section>
      <h1>식단 일지</h1>
      <p><a href={`/?page=meal_diaries&mode=create&member_id=${encodeURIComponent(memberId)}&meal_date=${date}`}>식단 기록 등록</a></p>
      <div className="food-toolbar">
        
        <label>조회 날짜
          <input type="date" name="meal_date" value={date} onChange={(event) => {
            if (event.target.value) {
              setResult(null)
              setDate(event.target.value)
            }
          }} />
        </label>
      </div>
      <p>
        <button type="button" onClick={() => { setResult(null); moveDate(-1) }}>이전 날짜</button>
        {' '}{date}{' '}
        <button type="button" onClick={() => { setResult(null); moveDate(1) }}>다음 날짜</button>{' '}
        <button type="button" onClick={() => setDate(new Date().toLocaleDateString('sv-SE'))}>오늘</button>
      </p>
      {!memberId && <p>로그인 상태를 확인해 주세요.</p>}
      {memberId && !validMemberId && <p>로그인 상태를 확인해 주세요.</p>}
      {validMemberId && !current && <p role="status">식단 기록을 불러오는 중입니다.</p>}
      {current?.message && <p role="alert">{current.message}</p>}
      {current?.meals?.length === 0 && <p>선택한 날짜에 식단 기록이 없습니다.</p>}
      <div className="food-card-grid">
        {current?.meals?.map((meal) => (
          <article className="food-card" key={meal.meal_diary_id}>
            <h2>{mealTypes[meal.meal_type] ?? meal.meal_type}</h2>
            <p>{meal.meal_time?.slice(11, 16) || '시각 미입력'}</p>
            {meal.foods.length === 0 ? <p>등록한 음식이 없습니다.</p> : (
              <ul>
                {meal.foods.map((food) => (
                  <li key={food.meal_diary_food_id}>
                    {current.names[food.food_id]} · {food.serving_g} g
                  </li>
                ))}
              </ul>
            )}
            {meal.memo && <p>{meal.memo}</p>}
            <div className="food-card__meta">
              <a href={'/?page=meal_diaries&section=meal_diary_foods&mode=create&meal_diary_id=' + meal.meal_diary_id}>+ 음식 추가</a>
              <a href={'/?page=meal_diaries&meal_diary_id=' + meal.meal_diary_id}>상세보기</a>
              <a href={'/?page=meal_diaries&mode=update&meal_diary_id=' + meal.meal_diary_id}>수정</a>
              <a href={'/?page=meal_diaries&mode=delete&meal_diary_id=' + meal.meal_diary_id}>삭제</a>
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}

export default MealDiaryList
