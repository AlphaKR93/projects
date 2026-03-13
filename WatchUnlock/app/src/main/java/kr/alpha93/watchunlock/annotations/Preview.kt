package kr.alpha93.watchunlock.annotations

import androidx.compose.ui.tooling.preview.Devices.FOLDABLE
import androidx.compose.ui.tooling.preview.Devices.PHONE
import androidx.compose.ui.tooling.preview.Preview


@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "Phone",
    device = PHONE,
    showSystemUi = true
)
@Preview(
    name = "Phone - Landscape",
    device = "spec:width=411dp,height=891dp,orientation=landscape,dpi=420",
    showSystemUi = true,
)
@Preview(
    name = "Unfolded Foldable",
    device = FOLDABLE,
    showSystemUi = true
)
public annotation class PreviewPhoneScreenSizes
