# zwz 残留全量清单

> 扫描时间：2026-12-13（删除历史日志与 SQL 兼容分支后复核）  
> 扫描范围：AssetFlow 仓库全部文本文件（排除 `.git` / `node_modules` / `dist` / `target` / `logs` / `.workbuddy-ai` / 本清单自身）  
> 匹配规则：大小写不敏感的字面量 `zwz`  
> 结论：**源码（`.java` / `.vue` / `.js` / `.ts` / `.css` / `.xml` / `.yml` / `.btl` / `.json`）中 0 处；需要动手改的 0 处**。

## 汇总

| 文件 | 出现次数 | 命中行数 | 性质 | 是否需处理 |
|---|---:|---:|---|---|
| `改动清单.md` | 1494 | 1301 | 清单文档自身记录旧名和改造前路径 | 否 |
| `front/src/views/home/home.less` | 44 | 1 | 单行 base64 图片数据内的随机子串 | 否，改了会破坏图片 |

已删除：`back/server.log`（改造前历史日志，2677 处）、`cleanup_demo.sql` 的 3 处注释与旧库兼容 LIKE 分支。

## 一、front/src/views/home/home.less（44 处）

全部位于**第 18 行**的 `data:image/jpeg;base64,...` 图片数据内，是 base64 字符随机组合恰好拼出 `zwz`，不是标识符。

| 序号 | 行号 | 字符偏移 | 上下文片段 |
|---:|---:|---:|---|
| 01 | 18 | 1832 | `...ZjpsaSB4bWw6bGFuZz0ieC1kZWZhdWx0Ij7lm77moIc8L3JkZjp...` |
| 02 | 18 | 4844 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 03 | 18 | 7324 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 04 | 18 | 8168 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 05 | 18 | 9012 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 06 | 18 | 9856 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 07 | 18 | 10396 | `...ICAgICAgICAgPC9zdE1mczpyZWZlcmVuY2U+CiAgICAgICAgICA...` |
| 08 | 18 | 10564 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 09 | 18 | 11384 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 10 | 18 | 11924 | `...ICAgICAgICAgPC9zdE1mczpyZWZlcmVuY2U+CiAgICAgICAgICA...` |
| 11 | 18 | 12092 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 12 | 18 | 13716 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 13 | 18 | 14256 | `...ICAgICAgICAgPC9zdE1mczpyZWZlcmVuY2U+CiAgICAgICAgICA...` |
| 14 | 18 | 14424 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 15 | 18 | 16048 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 16 | 18 | 16588 | `...ICAgICAgICAgPC9zdE1mczpyZWZlcmVuY2U+CiAgICAgICAgICA...` |
| 17 | 18 | 16756 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 18 | 18 | 18380 | `...ICAgICAgICAgIDxzdE1mczpyZWZlcmVuY2UgcmRmOnBhcnNlVHl...` |
| 19 | 18 | 18920 | `...ICAgICAgICAgPC9zdE1mczpyZWZlcmVuY2U+CiAgICAgICAgICA...` |
| 20 | 18 | 19088 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 21 | 18 | 19660 | `...ICAgICAgICAgPC9zdE1mczpyZWZlcmVuY2U+CiAgICAgICAgICA...` |
| 22 | 18 | 19828 | `...OmxpbmtGb3JtPkVtYmVkQnlSZWZlcmVuY2U8L3N0TWZzOmxpbmt...` |
| 23 | 18 | 48788 | `...AAAuSUVDIDYxOTY2LTIuMSBEZWZhdWx0IFJHQiBjb2xvdXIgc3B...` |
| 24 | 18 | 48864 | `...AAAuSUVDIDYxOTY2LTIuMSBEZWZhdWx0IFJHQiBjb2xvdXIgc3B...` |
| 25 | 18 | 49024 | `...Ni0yLjEAAAAAAAAAAAAAACxSZWZlcmVuY2UgVmlld2luZyBDb25...` |
| 26 | 18 | 64114 | `...EkGT6srhjSUrnXxxHAcizfwQZWZtV0/LEgurNdTl1pivFE1Lf9k...` |
| 27 | 18 | 84417 | `...9LW+239NvXcItnck1mksmG5qZwzqusjK0Nh43uS0tst1aQuLRsD...` |
| 28 | 18 | 259973 | `...4SW0b6xFoxaXRdDXpj1sXYT1ZwZMLR9I+2/eu3uFj+saYtrMUii...` |
| 29 | 18 | 263700 | `...KePdnc+w+57b9L+tI/8AEVUmZWZLlj7XPHdDKc047HX+ze4C7Sm...` |
| 30 | 18 | 264871 | `...2dWzyOLu65ItusdWqucwJ1xtzwz8GXHJE537k+mPtzvm3uDxtjc...` |
| 31 | 18 | 267687 | `...N7Zusua6L7YutpNsgyeI/DHgzwzg7po9WOSMlZmDxu+d34KW7PO...` |
| 32 | 18 | 275219 | `...1ddy+X2ziaNw17lttllGJp8oZwZ5mPlO/9ki05QVz3+r9zdUnof...` |
| 33 | 18 | 304504 | `...r5v4Z4zcWrbF6plEpUp8MVuSZWzy97abbrb7hGmmRlyyQlMXjkl...` |
| 34 | 18 | 318376 | `...+pdk6It9VnpHQydTpj1cHetxZwZes9Ud14Hu/wBs+4dvRv8A6Va...` |
| 35 | 18 | 319036 | `...erwnHLkxNOhvHLU13e4e5Z0iZWZcgifmZicc8sdEbxyIj79u62O...` |
| 36 | 18 | 347660 | `...PG46Gykn7lgubcvj18fjnjMsZWzyr9tXUyeD/Gb92LKTRVxRsPA...` |
| 37 | 18 | 352417 | `...u2xGjsYF+zftPVrpkysmlfT6ZWZzo5sTDVbomtS/tcq7bC22/Q2...` |
| 38 | 18 | 372284 | `...m6+NS/JAMIjaA0ur4x0kia1ZZWZkf3g0bgMhbmW2bhMrQIJjzxV...` |
| 39 | 18 | 377237 | `...fic17n7W3tm6679O+2Et1afSZwzFqhFMp88zmli9DaOQ07ldu3N...` |
| 40 | 18 | 408484 | `...X1Uy+3GkclNSrjuZtvKsRqFKZwzkdbQKdXGimmVaZWpcsXFsMls...` |
| 41 | 18 | 451983 | `...N1p+rtNS61yM/Vb6kI+P3Vxxzwzgq7G8ZqXuQV1lq0G3OfjQDyy...` |
| 42 | 18 | 509053 | `...xcWr7GynXcjl39m4HVBQrMw0zWZJPjiFUvVMkeL3rkce8i64gKC...` |
| 43 | 18 | 565836 | `...a5TqlWkUiJyVI9UM+fljCVWjZWZB7pClYEqvqcriZbtU+fTGUkb...` |
| 44 | 18 | 578606 | `...2ZjVHjP2CEsrM0jLFVVXL1roZWz3vlce62Lt0yG4ZotFiNPn0fH...` |

## 二、改动清单.md（1494 处 / 1301 行）

这是清单文档本身：第三部分专门列举改造前的 `zwz` 路径和类名，因此大量出现旧名属于文档内容，不是代码残留。

主要模式：

| 模式 | 次数 |
|---|---:|
| `ZwzNullUtils` | 95 |
| `cn.zwz.data.utils.ZwzNullUtils` | 32 |
| `ZwzLoginProperties` | 27 |
| `cn.zwz.basics.baseVo.Result` | 26 |
| `zwz` | 24 |
| `ZwzException` | 22 |
| `cn.zwz.basics.utils.ResultUtil` | 21 |
| `cn.zwz.basics.log.SystemLog` | 20 |
| `cn.zwz.basics.log.LogType` | 19 |
| `ZwzBaseEntity` | 19 |
| `cn.zwz.basics.baseClass.ZwzBaseEntity` | 18 |
| `/zwz/permission/getMenuList` | 17 |
| `cn.zwz.basics.baseVo.PageVo` | 16 |
| `cn.zwz.data.controller` | 16 |
| `zwzLoginProperties` | 14 |
| `cn.zwz.data.service` | 13 |
| `cn.zwz.data.serviceimpl` | 13 |
| `/zwz/department/getByParentId` | 12 |
| `/zwz/warehouseOut/getByPage` | 12 |
| `cn.zwz.basics.utils.PageUtil` | 12 |

命中行范围：第 13 ~ 1876 行，共 1301 行。完整行号（连续段已压缩）：

```text
13 15-16 31 39 42-46 49 64 98 105-106 115 118 169 176 184-187 191 201-204 208-214 220-222 226-228 232-237 241-410 414 416 418-420 422 424-436 438 440-461 463 465-480 482 484-486 488 490-492 494 496-498 500 502-503 505 507-508 510 512-513 515 517-518 520 522-523 525 527-528 530 532-535 537 539-542 544 546-549 551 553 555 557-560 562 564-578 580 582-583 585 587-588 590 592-594 596 598 600 602 604 606 608 610 612 614 616 618-630 632 634 636 638 640 642 644 646-654 656 658-661 663 665-669 671 673-676 678 680-681 683 685 687 689 691 693-699 701 703-704 706 708-709 711 713 715 717 719 721 723 725 727 729-732 734 736-737 739 741-759 761 763 765 767 769 771-776 778 780 782 784-791 793 795-801 803 805-820 822 824-839 841 843-852 854 856-871 873 875-893 895 897-899 901 903 905 907 909 911-917 919 921 923 925 927 929-965 967 969-974 976 978 980 982-985 987 989-993 995 997 999 1001-1005 1007 1009-1019 1021 1023 1025 1027-1028 1030 1032-1053 1055 1057 1059 1061-1064 1066 1068-1089 1091 1093-1102 1104 1106-1122 1124 1126-1152 1154 1156-1160 1162 1164-1178 1180 1182-1202 1204 1206-1218 1220 1222-1238 1240 1242-1252 1254 1256-1271 1273 1275-1278 1280 1282-1291 1293 1295-1308 1310 1312-1331 1333 1335-1338 1340 1342-1343 1345 1347-1348 1350 1352-1353 1355 1357-1358 1360 1362-1363 1365 1367-1368 1370 1372-1373 1375 1377-1378 1380 1382-1383 1385 1387-1388 1390 1392-1393 1395 1397-1399 1401 1403-1406 1408 1410-1413 1415 1417-1419 1421 1423-1426 1428 1430-1432 1434 1436-1438 1440 1442-1445 1447 1449-1452 1454 1456-1458 1460 1462-1464 1466 1468-1473 1475 1477-1479 1481 1483-1484 1486 1488-1489 1491 1493-1494 1496 1498-1499 1501 1503-1504 1506 1508-1509 1511 1513-1514 1516 1518-1519 1521 1523-1524 1526 1528-1529 1531 1533-1534 1536 1538-1539 1541 1543-1547 1549 1551-1554 1556 1558-1561 1563 1565-1568 1570 1572-1575 1577 1579-1582 1584 1586-1589 1591 1593-1596 1598 1600-1603 1605 1607-1610 1612 1614-1617 1619 1621-1624 1626 1628-1631 1633 1635-1637 1639 1641-1643 1645 1647-1649 1651 1653-1665 1667 1669-1670 1672 1674 1676 1678 1680 1682 1684 1686 1688 1690 1692 1694 1696 1698 1700 1702 1704 1706 1708 1710 1712 1714 1716 1718 1720 1722-1736 1738 1740-1754 1756 1758-1760 1762 1764-1766 1768 1770-1771 1773 1775-1776 1778 1780-1781 1783 1785-1786 1788 1790-1793 1795 1797-1800 1804-1816 1820-1821 1825-1826 1830-1836 1840-1842 1846 1850 1854-1855 1859 1863 1867 1871-1872 1876
```

## 结论

- 需要动手改的 `zwz`：**0 处**。
- `home.less` 的 44 处不能改：它们在 base64 图片数据内部，替换会损坏图片。
- `改动清单.md` 是历史文档；如需彻底清零，删除该文件或更新其中旧名即可，与代码无关。
