package min.boot.healthmate.member_foods.controller;

import lombok.RequiredArgsConstructor;
import min.boot.healthmate.member_foods.dto.MemberFoodDto;
import min.boot.healthmate.member_foods.service.MemberFoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

// 내 음식 API 요청을 받아 Service를 호출하고 결과 또는 HTTP 상태를 반환합니다.
@RestController
@RequiredArgsConstructor
public class MemberFoodController {

    // 회원 데이터의 기존 조회 또는 저장 기능을 사용합니다.
    private final MemberFoodService memberFoodService;

    // 본인 즐겨찾기 음식만 검색·정렬하고 페이지 단위로 반환합니다.
    @GetMapping("/api/member-foods/favorites")
    public Page<MemberFoodDto> searchFavorites(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "sort", defaultValue = "asc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<MemberFoodDto> result = memberFoodService.searchFavorites(memberId, keyword, sort, page, size);
        return result;
    }

    // 본인이 즐겨찾기로 등록한 음식 번호만 반환합니다.
    @GetMapping("/api/member-foods/favorite-food-ids")
    public List<Long> findFavoriteFoodIds(@RequestParam("member_id") Long memberId) {
        return memberFoodService.findFavoriteFoodIds(memberId);
    }

    // 요청한 음식을 회원의 즐겨찾기에 추가하고 성공 시 204를 반환합니다.
    @PutMapping("/api/member-foods/favorites/{foodId}")
    public ResponseEntity<Void> registerFavorite(@RequestParam("member_id") Long memberId, @PathVariable Long foodId) {
        memberFoodService.setFavorite(memberId, foodId, true);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 음식을 삭제하지 않고 즐겨찾기 상태를 해제합니다.
    @DeleteMapping("/api/member-foods/favorites/{foodId}")
    public ResponseEntity<Void> removeFavorite(@RequestParam("member_id") Long memberId, @PathVariable Long foodId) {
        memberFoodService.setFavorite(memberId, foodId, false);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 내 음식의 검색어, 정렬 방향과 페이지 조건을 받아 조회 결과를 반환합니다.
    @GetMapping("/api/member-foods/search")
    public Page<MemberFoodDto> searchMemberFoods(
            @RequestParam("member_id") Long memberId,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "sort", defaultValue = "asc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<MemberFoodDto> result = memberFoodService.searchMemberFoods(memberId, keyword, sort, page, size);
        return result;
    }

    // 내 음식 전체 목록을 Service에 요청해 반환합니다.
    @GetMapping("/api/member-foods")
    public List<MemberFoodDto> findAllMemberFoods() {
        return memberFoodService.findAllMemberFoods();
    }

    // 내 음식 번호로 상세 데이터를 조회합니다.
    @GetMapping("/api/member-foods/{memberFoodId}")
    public MemberFoodDto findMemberFoodById(@PathVariable Long memberFoodId) {
        return memberFoodService.findMemberFoodById(memberFoodId);
    }

    // 내 음식 등록 요청을 Service로 전달합니다.
    @PostMapping("/api/member-foods")
    public ResponseEntity<MemberFoodDto> insertMemberFood(
            @RequestBody MemberFoodDto memberFoodDto
    ) {
        MemberFoodDto savedMemberFood = memberFoodService.insertMemberFood(memberFoodDto);
        return new ResponseEntity<>(savedMemberFood, HttpStatus.CREATED);
    }

    // 내 음식 번호와 수정할 DTO를 Service에 전달합니다.
    @PutMapping("/api/member-foods/{memberFoodId}")
    public ResponseEntity<MemberFoodDto> updateMemberFood(
            @PathVariable Long memberFoodId,
            @RequestBody MemberFoodDto memberFoodDto
    ) {
        MemberFoodDto updatedMemberFood = memberFoodService.updateMemberFood(
                memberFoodId,
                memberFoodDto
        );
        return new ResponseEntity<>(updatedMemberFood, HttpStatus.OK);
    }

    // 내 음식 삭제를 Service에 요청하고, 성공 응답을 반환합니다.
    @DeleteMapping("/api/member-foods/{memberFoodId}")
    public ResponseEntity<Void> deleteMemberFood(@PathVariable Long memberFoodId) {
        memberFoodService.deleteMemberFood(memberFoodId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

