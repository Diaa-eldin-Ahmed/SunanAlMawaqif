package com.sunan.almawaqif.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.R

@Composable
fun SunanBrandMark(
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
) {
  Image(
    painter = painterResource(id = R.drawable.ic_brand_logo),
    contentDescription = "شعار سنن المواقف",
    contentScale = ContentScale.Crop,
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(10.dp)),
  )
}
