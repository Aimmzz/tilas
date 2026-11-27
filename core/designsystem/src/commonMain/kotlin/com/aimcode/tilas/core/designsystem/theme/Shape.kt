package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// DESIGN.md §4.

public val TilasShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Bentuk yang tidak punya slot di M3 Shapes. */
public object TilasShapeTokens {
    public val Pill: RoundedCornerShape = RoundedCornerShape(50)
    public val Button: RoundedCornerShape = RoundedCornerShape(14.dp)
    public val Fab: RoundedCornerShape = RoundedCornerShape(18.dp)
    public val Field: RoundedCornerShape = RoundedCornerShape(14.dp)
    public val SheetTop: RoundedCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}
