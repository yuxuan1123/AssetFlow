import areaData from "area-data";

// area-data 的 pca 结构：{ "86": {省code: 省名}, 省code: {市code: 市名}, ... }
const pca = areaData.pca || areaData;

// 省、市两级级联数据，value 使用行政区划编码，与原 al-cascader 的 level=2 保持一致
export const areaCascaderData = Object.keys(pca["86"]).map(provinceCode => ({
    value: provinceCode,
    label: pca["86"][provinceCode],
    children: Object.keys(pca[provinceCode] || {}).map(cityCode => ({
        value: cityCode,
        label: pca[provinceCode][cityCode]
    }))
}));
