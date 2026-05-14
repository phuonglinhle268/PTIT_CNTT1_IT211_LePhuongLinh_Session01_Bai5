package org.example.java_web_service_session01_bai5.controller;

import org.example.java_web_service_session01_bai5.exception.InvalidWishException;
import org.example.java_web_service_session01_bai5.exception.WishLimitExceededException;
import org.example.java_web_service_session01_bai5.model.Item;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/genie")
public class GenieController {

    private List<Item> items = new ArrayList<>();
    private List<String> wishHistory = new ArrayList<>();
    private Long nextId = 1L;
    private static int remainingWishes = 3;

    private void checkWishLimit() {
        if (remainingWishes <= 0) {
            wishHistory.add("Hết lượt ước");
            throw new WishLimitExceededException("Thần đèn đã hết lượt ước!");
        }
        remainingWishes--;
    }

    // tạo
    @PostMapping("/items")
    public ResponseEntity<Item> createItem(
            @RequestBody Item item
    ) {
        checkWishLimit();

        if (item.getName() == null || item.getName().trim().isEmpty()) {
            wishHistory.add("Từ chối: Tạo item thiếu tên");
            throw new InvalidWishException("Tên vật phẩm không được để trống!");
        }
        item.setId(nextId++);
        item.setStatus("NEW");

        items.add(item);

        wishHistory.add("Đã tạo item: " + item.getName());

        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    // đổi trạng thái
    @PutMapping("/items/{id}")
    public ResponseEntity<Item> updateItemStatus(
            @PathVariable Long id,
            @RequestBody Item request) {

        checkWishLimit();

        Optional<Item> existingItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {
            Item item = existingItem.get();
            item.setStatus(request.getStatus());

            wishHistory.add("Đã đổi trạng thái item ID " + id);

            return new ResponseEntity<>(item, HttpStatus.OK);
        }

        wishHistory.add("Không tìm thấy item ID " + id);
        throw new InvalidWishException("Không tìm thấy vật phẩm");
    }

    // nhận tiên tri
    @GetMapping("/fortune")
    public ResponseEntity<Map<String, String>> getFortune() {
        checkWishLimit();

        List<String> fortunes = Arrays.asList(
                "May mắn",
                "Kiên trì",
                "Cố gắng"
        );

        Random random = new Random();
        String fortune = fortunes.get(random.nextInt(fortunes.size()));

        Map<String, String> response = new HashMap<>();

        response.put("fortune", fortune);

        wishHistory.add("Đã nhận lời tiên tri");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/history")
    public ResponseEntity<List<String>> getWishHistory() {
        return new ResponseEntity<>(wishHistory, HttpStatus.OK);
    }
}


//1. Thiết kế API cho 3 điều ước
//Tạo vật phẩm may mắn:	POST	/api/genie/items
//Đổi trạng thái vật phẩm: PUT	/api/genie/items/{id}
//Nhận lời tiên tri ngẫu nhiên:	GET	/api/genie/fortune

//2. Vì sao chọn các HTTP Method này?
//POST: tạo dữ liệu mới
//Ví dụ: tạo item may mắn

//PUT: cập nhật dữ liệu
//Ví dụ: đổi trạng thái item

//GET:
//lấy dữ liệu
//không thay đổi trạng thái server
//
//Ví dụ: lấy lời tiên tri


//3. HTTP Status Code phù hợp
//Tạo điều ước thành công: 201 Created
//Lấy dữ liệu thành công: 200 OK
//Cập nhật thành công: 200 OK

//4. Khi hết lượt ước
//Nếu đã dùng quá 3 lượt: 403 Forbidden

//5. Khi dữ liệu không hợp lệ: 400 Bad Request

//6. Lưu lịch sử điều ước
//
//Có thể dùng: List<String> wishHistory = new ArrayList<>();
//
//Mỗi lần:thành công, thất bại, bị từ chối
// -> đều lưu vào danh sách.

//7. API xem lịch sử
//GET /api/genie/history