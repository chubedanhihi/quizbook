package com.example.dacs3.data.model

import com.example.dacs3.data.model.Book

data class CartItem(
    val book: Book,
    var quantity: Int = 1
)