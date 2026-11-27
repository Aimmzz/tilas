package com.aimcode.tilas.core.common

import kotlin.uuid.Uuid

/** Pembuat ID entitas (UUID string, SPEC §6). Bisa diganti di test supaya ID deterministik. */
public fun interface IdGenerator {
    public fun newId(): String
}

public object UuidIdGenerator : IdGenerator {
    override fun newId(): String = Uuid.random().toString()
}
