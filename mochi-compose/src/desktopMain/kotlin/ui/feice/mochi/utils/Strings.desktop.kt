// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.utils

import androidx.compose.runtime.Composable
import java.util.Locale

private class Translation(val en: String, val zh: String, val es: String)

private val translations = mapOf(
    MochiString.Back to Translation("Back", "返回", "Atrás"),
    MochiString.Search to Translation("Search", "搜索", "Buscar"),
    MochiString.Clear to Translation("Clear", "清除", "Borrar"),
    MochiString.Cancel to Translation("Cancel", "取消", "Cancelar"),
    MochiString.Done to Translation("Done", "完成", "Listo"),
    MochiString.PreviousField to Translation("Previous field", "上一项", "Campo anterior"),
    MochiString.NextField to Translation("Next field", "下一项", "Campo siguiente"),
    MochiString.HidePassword to Translation("Hide password", "隐藏密码", "Ocultar contraseña"),
    MochiString.ShowPassword to Translation("Show password", "显示密码", "Mostrar contraseña"),
    MochiString.RemoveLabel to Translation("Remove %1\$s", "移除 %1\$s", "Quitar %1\$s"),
    MochiString.MoreActions to Translation("More actions", "更多操作", "Más acciones"),
    MochiString.DismissTip to Translation("Dismiss tip", "关闭提示", "Cerrar sugerencia"),
    MochiString.Index to Translation("Index", "索引", "Índice"),
    MochiString.PageOf to Translation("Page %1\$d of %2\$d", "第 %1\$d 页，共 %2\$d 页", "Página %1\$d de %2\$d"),
    MochiString.Hours to Translation("hr", "小时", "h"),
    MochiString.Minutes to Translation("min", "分钟", "min"),
    MochiString.Seconds to Translation("sec", "秒", "s"),
    MochiString.Color to Translation("Color", "颜色", "Color"),
    MochiString.CustomThemeColor to Translation("Custom theme color", "自定义主题色", "Color de tema personalizado"),
    MochiString.CustomColor to Translation("Custom color", "自定义颜色", "Color personalizado"),
    MochiString.ThemeColor to Translation("Theme color", "主题色", "Color del tema"),
    MochiString.Close to Translation("Close", "关闭", "Cerrar"),
    MochiString.Grid to Translation("Grid", "网格", "Cuadrícula"),
    MochiString.Spectrum to Translation("Spectrum", "色谱", "Espectro"),
    MochiString.Sliders to Translation("Sliders", "滑块", "Reguladores"),
    MochiString.Opacity to Translation("Opacity", "不透明度", "Opacidad"),
    MochiString.Hue to Translation("Hue", "色相", "Matiz"),
    MochiString.Saturation to Translation("Saturation", "饱和度", "Saturación"),
    MochiString.Chroma to Translation("Chroma", "彩度", "Croma"),
    MochiString.Lightness to Translation("Lightness", "明度", "Luminosidad"),
    MochiString.Red to Translation("Red", "红", "Rojo"),
    MochiString.Green to Translation("Green", "绿", "Verde"),
    MochiString.Blue to Translation("Blue", "蓝", "Azul"),
    MochiString.RecentColor to Translation("Recently used color", "最近使用颜色", "Color reciente"),
    MochiString.RevertInitialColor to Translation("Revert to initial color", "还原初始颜色", "Restaurar color inicial"),
    MochiString.HexColorValue to Translation("Hex color value", "十六进制色值", "Valor hexadecimal de color"),
    MochiString.PreviousMonth to Translation("Previous month", "上个月", "Mes anterior"),
    MochiString.NextMonth to Translation("Next month", "下个月", "Mes siguiente"),
    MochiString.DismissToast to Translation("Dismiss notification", "关闭提示", "Cerrar aviso"),
    MochiString.BackOneLevel to Translation("Back one level", "返回上一级", "Volver al nivel anterior"),
    MochiString.CloseRadialMenu to Translation("Close radial menu", "关闭轮盘菜单", "Cerrar menú radial"),
    MochiString.BackToParentMenu to Translation("Back to previous menu", "返回上一级菜单", "Volver al menú anterior"),
    MochiString.CloseMenu to Translation("Close menu", "关闭菜单", "Cerrar menú"),
    MochiString.Menu to Translation("Menu", "菜单", "Menú"),
    MochiString.Submenu to Translation("Submenu", "子菜单", "Submenú"),
    MochiString.OpenPreview to Translation("Open preview", "打开预览", "Abrir vista previa"),
    MochiString.MessagePlaceholder to Translation("Message…", "发消息…", "Mensaje…"),
    MochiString.CancelReply to Translation("Cancel reply", "取消回复", "Cancelar respuesta"),
    MochiString.Send to Translation("Send", "发送", "Enviar"),
    MochiString.Remove to Translation("Remove", "移除", "Quitar"),
    MochiString.HideAttachments to Translation("Hide attachments", "收起附件面板", "Ocultar adjuntos"),
    MochiString.ShowAttachments to Translation("Show attachments", "展开附件面板", "Mostrar adjuntos"),
    MochiString.EditActionsMore to Translation("Edit actions…", "编辑操作…", "Editar acciones…"),
    MochiString.EditActions to Translation("Edit actions", "编辑操作", "Editar acciones"),
    MochiString.CloseShareSheet to Translation("Close share sheet", "关闭分享面板", "Cerrar panel para compartir"),
    MochiString.Favorites to Translation("Favorites", "个人收藏", "Favoritos"),
    MochiString.NoFavoriteActions to Translation("No favorite actions", "暂无收藏操作", "No hay acciones favoritas"),
    MochiString.ReorderActionsHint to
        Translation(
            "Press and hold an action, then drag it to reorder.",
            "长按操作行并上下拖动可调整显示顺序。",
            "Mantén pulsada una acción y arrástrala para cambiar el orden.",
        ),
    MochiString.OtherActions to Translation("Other actions", "其他操作", "Otras acciones"),
    MochiString.AddLabel to Translation("Add %1\$s", "添加 %1\$s", "Añadir %1\$s"),
    MochiString.Collapse to Translation("Collapse", "收起", "Contraer"),
    MochiString.ExpandCardStack to Translation("Expand cards", "展开卡片组", "Expandir tarjetas"),
    MochiString.ClearAll to Translation("Clear all", "清除全部", "Borrar todo"),
    MochiString.RemoveTopCard to Translation("Remove top card", "移除顶层卡片", "Quitar la tarjeta superior"),
    MochiString.PreviousPageOf to Translation("Previous page (%1\$d of %2\$d)", "上一页（%1\$d/%2\$d）", "Página anterior (%1\$d de %2\$d)"),
    MochiString.NextPageOf to Translation("Next page (%1\$d of %2\$d)", "下一页（%1\$d/%2\$d）", "Página siguiente (%1\$d de %2\$d)"),
    MochiString.MoreReactions to Translation("More reactions", "更多表情", "Más reacciones"),
    MochiString.EditMenu to Translation("Edit menu", "编辑菜单", "Menú de edición"),
)

@Composable
internal actual fun stringResource(id: MochiString, vararg args: Any): String {
    val locale = Locale.getDefault()
    val translation = translations.getValue(id)
    val pattern = when (locale.language) {
        "zh" -> translation.zh
        "es" -> translation.es
        else -> translation.en
    }
    return if (args.isEmpty()) pattern else pattern.format(locale, *args)
}
