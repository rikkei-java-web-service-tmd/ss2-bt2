# Bài 2 - Customer API: POST và PUT

## Phân tích logic

Trong RESTful API, `POST` và `PUT` có mục đích khác nhau.

`POST` thường được dùng để tạo mới tài nguyên. Khi client gửi yêu cầu `POST`, server có thể sinh ra một tài nguyên mới với ID mới. Vì vậy, `POST` thường **không có tính idempotent** — nếu gửi cùng một request `POST` nhiều lần, server có thể tạo ra nhiều bản ghi khác nhau.

`PUT` thường được dùng để cập nhật hoặc thay thế một tài nguyên đã tồn tại tại một URL cụ thể. URL thường chứa ID của tài nguyên cần cập nhật, ví dụ:

```http
PUT /api/customers/1
```

`PUT` **có tính idempotent** — nếu client gửi cùng một request `PUT` nhiều lần với cùng dữ liệu, kết quả cuối cùng vẫn giống nhau. Bản ghi có ID tương ứng chỉ được cập nhật, không bị tạo thêm bản ghi mới.

---

## Nguyên nhân lỗi trong mã nguồn ban đầu

Trong mã nguồn ban đầu, phương thức `createOrUpdateCustomer()` dùng `POST` cho cả hai tác vụ: tạo mới và cập nhật.

Nếu request có `id`, chương trình sẽ tìm khách hàng theo `id`. Nếu tìm thấy thì cập nhật. Nhưng nếu **không tìm thấy**, chương trình lại thực hiện:

```java
customers.add(customer);
```

Đây là **lỗi logic nghiêm trọng** vì:

- Thao tác cập nhật không được phép sinh thêm bản ghi mới.
- Khi người dùng bấm cập nhật quá nhanh hoặc client gửi lại request nhiều lần, dữ liệu có thể bị **trùng lặp** và **không nhất quán**.

---

## Cách khắc phục

Cần tách riêng thành hai API độc lập:

**Tạo mới khách hàng:**

```http
POST /api/v1/customers
```

**Cập nhật khách hàng đã tồn tại:**

```http
PUT /api/v1/customers/{id}
```

Nếu khách hàng cần cập nhật không tồn tại, API `PUT` phải trả về:

```http
404 Not Found
```

| Phương thức | Endpoint | Mục đích | Idempotent |
|-------------|----------|----------|------------|
| `POST` | `/api/v1/customers` | Tạo mới khách hàng | Không |
| `PUT` | `/api/v1/customers/{id}` | Cập nhật khách hàng | Có |