package com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model

class DuplicateSneakerNameException(val name: String) : Exception("A sneaker named \"$name\" already exists")
