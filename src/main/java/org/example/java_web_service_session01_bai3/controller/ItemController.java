package org.example.java_web_service_session01_bai3.controller;

import org.example.java_web_service_session01_bai3.model.Item;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private List<Item> items = new ArrayList<>();
    private Long nextId = 1L;

    // GET Item theo ID
    @GetMapping(
            value = "/{id}",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {

        Optional<Item> item = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (item.isPresent()) {
            return new ResponseEntity<>(item.get(), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping(
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Item> createItem(@RequestBody Item item) {

        item.setId(nextId);

        nextId++;

        items.add(item);

        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    @PutMapping(
            value = "/{id}",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Item> updateItem(
            @PathVariable Long id,
            @RequestBody Item itemDetails) {

        Optional<Item> existingItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {

            Item item = existingItem.get();

            item.setName(itemDetails.getName());
            item.setQuantity(itemDetails.getQuantity());

            return new ResponseEntity<>(item, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {

        Optional<Item> existingItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();

        if (existingItem.isPresent()) {

            items.remove(existingItem.get());

            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}


//1. Vai trò của HTTP Status Code trong REST API
//HTTP Status Code giúp client biết:
//request thành công hay thất bại
//lỗi thuộc loại nào
//cách xử lý phù hợp

//Ví dụ:
//200 OK: Thành công
//201 Created: Tạo dữ liệu thành công
//204 No Content: xóa thành công
//404 Not Found: Không tìm thấy dữ liệu
//500 Internal Server Error: Lỗi phía server

//2. Vì sao không nên trả về null?
//Ví dụ sai:
//@GetMapping("/{id}")
//public Item getItem(@PathVariable Long id) {
//    return null;
//}

//Client có thể nhận: null / {}
//Nhưng:
//không biết item không tồn tại
//không biết server lỗi hay dữ liệu rỗng
//-> khó xử lý.

//Nên dùng:
// return new ResponseEntity<>(HttpStatus.NOT_FOUND);

//Khi đó API trả: 404 Not Found

//3. Content Negotiation là gì?
//Client có thể yêu cầu dữ liệu theo format mong muốn thông qua header:
//JSON: Accept: application/json
//XML: Accept: application/xml
//Spring Boot sẽ tự trả về đúng định dạng.

//4. Vì sao cần Jackson Dataformat XML?
//Mặc định Spring Boot hỗ trợ JSON tốt.
//Nếu không có:
//request XML sẽ lỗi
//thường trả: 406 Not Acceptable