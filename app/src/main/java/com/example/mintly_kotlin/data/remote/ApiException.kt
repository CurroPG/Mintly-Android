package com.example.mintly_kotlin.data.remote

import java.io.IOException

class ApiException(val code: Int, message: String) : IOException(message)
