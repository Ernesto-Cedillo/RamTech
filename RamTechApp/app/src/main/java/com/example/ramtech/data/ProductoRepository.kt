package com.example.ramtech.data

import kotlinx.coroutines.flow.Flow

class ProductoRepository(
    private val productoDAO: ProductoDAO
){
    fun obtenerTodos(): Flow<List<Producto>>{
        return productoDAO.obtenerTodos()
    }

    suspend fun obtenerPorID(id: Int) : Producto? {
        return productoDAO.obtenerPorID(id)
    }

    suspend fun insertar(producto: Producto){
        productoDAO.insertar(producto)
    }

    suspend fun actualizar(producto: Producto){
        productoDAO.actualizar(producto)
    }

    suspend fun eliminar(producto: Producto){
        productoDAO.eliminar(producto)
    }
}

