package com.example.data

import kotlinx.coroutines.flow.Flow

class FashionRepository(private val dao: FashionDao) {

    val allMeasurements: Flow<List<MeasurementProfile>> = dao.getAllMeasurements()
    val allOrders: Flow<List<BespokeOrder>> = dao.getAllOrders()

    suspend fun saveMeasurementProfile(profile: MeasurementProfile): Long {
        return dao.insertMeasurement(profile)
    }

    suspend fun deleteMeasurementProfile(profile: MeasurementProfile) {
        dao.deleteMeasurement(profile)
    }

    suspend fun saveBespokeOrder(order: BespokeOrder): Long {
        return dao.insertOrder(order)
    }

    suspend fun deleteBespokeOrderById(orderId: Long) {
        dao.deleteOrderById(orderId)
    }
}
