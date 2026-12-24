<#include "mcitems.ftl">
<#if data.defining>
String
<#else>
"${StringUtils.camelToSnake(field$name?replace(" ", ""))?lower_case}", <#if field$value??>net.minecraft.item.Item.itemRegistry.getNameForObject(${mappedMCItemToItem(generator.map(field$value, "blocksitems"))})</#if>
</#if>
