package com.goldencoffee.sample

import com.goldencoffee.model.Category
import com.goldencoffee.model.Product

object SampleData {
    val categories = listOf(
        Category(1L, "Cà Phê", "coffee", "", true, null),
        // Đổi "milktea" thành "trasua" để khớp với dữ liệu sản phẩm
        Category(2L, "Trà Sữa", "trasua", "", true, null),
        Category(3L, "Đá Xay", "smoothie", "", true, null),
        Category(4L, "Bánh Ngọt", "dessert", "", true, null)
    )

    val products = listOf(
        // Coffee
        Product(1L, "Cà Phê Đen",   "Hương vị cà phê truyền thống đậm đà", 29000.0,
            "", 4.8, 1L, "Cà Phê", "coffee", true, null),
        Product(2L, "Bạc Xỉu", "Sự kết hợp hoàn hảo giữa sữa và cà phê", 35000.0,
            "", 4.5, 1L, "Cà Phê", "coffee", true, null),
        Product(3L, "Cà Phê Nâu", "Đậm đà hương vị truyền thống Việt Nam", 32000.0,
            "", 4.7, 1L, "Cà Phê", "coffee", true, null),
        Product(4L, "Cà Phê Đà Lạt", "Hương thơm dịu nhẹ từ cao nguyên", 45000.0,
            "", 4.9, 1L, "Cà Phê", "coffee", true, null),

        // Milk Tea
        Product(7L, "ÔLong Nhài Sữa", "Ô Long Nhài Sữa là sự kết hợp hoàn hảo giữa Trà Ô Long Đặc Sản đậm đà cùng hương nhài thơm tinh tế", 39000.0,
            "https://raw.githubusercontent.com/hnam1204/Images_Golden/main/ic_nhaisua.jpg", 4.2, 2L, "Trà Sữa", "trasua", true, null)
    )
}