#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
专病Mock数据生成脚本
为13种专病生成JSON格式的测试数据
"""

import json
import random
from datetime import datetime, timedelta

# 随机种子
random.seed(42)

# 中文姓名库
surnames = ['张', '李', '王', '刘', '陈', '杨', '赵', '黄', '周', '吴', '徐', '孙', '马', '朱', '胡', '林', '郭', '何', '高', '罗']
given_male = ['建国', '志强', '明', '伟', '强', '军', '勇', '海', '平', '磊', '超', '涛', '鹏', '杰', '刚', '俊', '浩', '华', '飞', '刚']
given_female = ['秀英', '丽', '敏', '芳', '娟', '静', '霞', '艳', '玲', '燕', '娜', '梅', '婷', '红', '琳', '晓', '颖', '佳', '芳', '艳']

def generate_patient_id(index):
    """生成患者ID"""
    return f"P2026{index:04d}"

def generate_patient_name():
    """生成随机中文姓名"""
    gender = random.choice(['男', '女'])
    name = random.choice(surnames)
    if gender == '男':
        name += random.choice(given_male)
    else:
        name += random.choice(given_female)
    return name, gender

def generate_timestamp():
    """生成随机时间戳"""
    days_ago = random.randint(1, 20)
    base_time = datetime.now() - timedelta(days=days_ago)
    return base_time.strftime("%Y-%m-%d %H:%M:%S")

def generate_gout_data(count=15):
    """生成痛风数据"""
    data = []
    start_index = 61

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(35, 70)
        if gender == '男' and random.random() > 0.3:
            pass  # 保持男性
        elif gender == '女' and random.random() > 0.3:
            gender = '男'

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "GOUT",
            "diseaseName": "痛风",
            "uricAcid": round(random.uniform(400, 700), 1),
            "lastAttackDate": f"2026-03-{random.randint(1, 20)}",
            "attackFrequency": random.choice(['每月1-2次', '每季1-2次', '每年1-2次', '偶发']),
            "jointInvolved": random.choice(['第一跖趾关节', '踝关节', '膝关节', '腕关节', '多关节']),
            "tophiCount": random.randint(0, 4),
            "kidneyStones": random.random() > 0.8,
            "dietCompliance": random.choice(['良好', '一般', '较差']),
            "medication": random.choice(['别嘌醇', '非布司他', '苯溴马隆', '秋水仙碱']),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_asthma_data(count=15):
    """生成哮喘数据"""
    data = []
    start_index = 76

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(20, 60)

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "ASTHMA",
            "diseaseName": "支气管哮喘",
            "actScore": random.randint(10, 25),
            "controlLevel": random.choice(['完全控制', '部分控制', '未控制']),
            "asthmaType": random.choice(['过敏性', '非过敏性', '运动诱发', '职业性']),
            "pef": random.randint(350, 500),
            "inhalerUse": random.randint(5, 25),
            "oralSteroidUse": random.random() > 0.8,
            "allergy": random.choice(['粉尘', '花粉', '宠物', '冷空气', '无']),
            "nightSymptom": random.randint(0, 3),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_chronic_bronchitis_data(count=10):
    """生成慢性支气管炎数据"""
    data = []
    start_index = 91

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(45, 70)
        if random.random() > 0.3:
            gender = '男'

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "CHRONIC_BRONCHITIS",
            "diseaseName": "慢性支气管炎",
            "coughDuration": f"{random.randint(3, 8)}年",
            "coughSeverity": random.choice(['轻度', '中度', '重度']),
            "sputumVolume": random.choice(['少量', '中等', '大量']),
            "sputumType": random.choice(['白色黏痰', '黄色脓痰', '血痰']),
            "dyspneaGrade": random.choice(['0级', '1级', '2级', '3级']),
            "winterExacerbation": random.randint(1, 5),
            "antibioticUse": random.randint(2, 12),
            "lungSounds": random.choice(['干啰音', '湿啰音', '呼吸音粗', '正常']),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_cor_pulmonale_data(count=15):
    """生成肺源性心脏病数据"""
    data = []
    start_index = 101

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(55, 80)

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "COR_PULMONALE",
            "diseaseName": "肺源性心脏病",
            "nyhaClass": random.choice(['I级', 'II级', 'III级', 'IV级']),
            "bnp": random.randint(100, 1100),
            "pulmonaryArteryPressure": random.randint(20, 50),
            "rightVentricleSize": random.choice(['正常', '轻度增大', '中度增大', '重度增大']),
            "edema": random.choice(['无', '轻度', '中度', '重度']),
            "oxygenSaturation": round(random.uniform(85, 95), 1),
            "diureticDose": f"{random.randint(20, 100)}mg",
            "primaryDisease": random.choice(['慢阻肺', '间质性肺病', '肺栓塞']),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_pulmonary_embolism_data(count=10):
    """生成肺栓塞数据"""
    data = []
    start_index = 116

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(35, 65)

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "PULMONARY_EMBOLISM",
            "diseaseName": "肺栓塞",
            "dDimer": random.randint(500, 2500),
            "wellsScore": random.randint(1, 9),
            "ctpaResult": random.choice(['阳性', '阴性', '既往阳性']),
            "embolismLocation": random.choice(['双侧', '单侧', '中央型', '周围型']),
            "anticoagulant": random.choice(['华法林', '利伐沙班', '达比加群', '阿哌沙班']),
            "anticoagulantDuration": f"{random.randint(3, 9)}月",
            "recurrenceRisk": random.choice(['低', '中', '高']),
            "inr": round(random.uniform(1.5, 3.0), 2) if random.random() > 0.5 else None,
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_hepatitis_b_data(count=15):
    """生成慢性乙型肝炎数据"""
    data = []
    start_index = 126

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(25, 60)
        if random.random() > 0.4:
            gender = '男'

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "HEPATITIS_B",
            "diseaseName": "慢性乙型肝炎",
            "hbvDNA": random.randint(10000, 1010000),
            "hbsAg": '阳性' if random.random() > 0.2 else '阴性',
            "hbeAg": '阳性' if random.random() > 0.6 else '阴性',
            "alt": random.randint(20, 220),
            "ast": random.randint(20, 200),
            "fibrosisStage": random.choice(['S0', 'S1', 'S2', 'S3', 'S4']),
            "antiviralTherapy": random.random() > 0.4,
            "medication": random.choice(['恩替卡韦', '替诺福韦', '丙酚替诺福韦', '干扰素']),
            "treatmentDuration": f"{random.randint(1, 6)}年",
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_osteoporosis_data(count=15):
    """生成骨质疏松症数据"""
    data = []
    start_index = 141

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(55, 80)
        if random.random() > 0.25:
            gender = '女'

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "OSTEOPOROSIS",
            "diseaseName": "骨质疏松症",
            "tScore": round(random.uniform(-4.0, -1.0), 1),
            "bmd": round(random.uniform(0.6, 0.8), 3),
            "measurementSite": random.choice(['腰椎', '髋部', '前臂']),
            "fraxScore": random.randint(5, 25),
            "fractureHistory": random.random() > 0.6,
            "fractureSite": random.choice(['腰椎', '髋部', '腕部', '胸椎', '无']),
            "fallRisk": random.choice(['低', '中', '高']),
            "medication": random.choice(['双膦酸盐', 'SERMs', '地舒单抗', '特立帕肽']),
            "vitaminD": random.randint(10, 30),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_rheumatoid_arthritis_data(count=15):
    """生成类风湿关节炎数据"""
    data = []
    start_index = 156

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(30, 65)
        if random.random() > 0.25:
            gender = '女'

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "RHEUMATOID_ARTHRITIS",
            "diseaseName": "类风湿关节炎",
            "das28Score": round(random.uniform(1.0, 5.0), 2),
            "acrScore": random.choice(['轻', '中', '重']),
            "tenderJointCount": random.randint(2, 22),
            "swollenJointCount": random.randint(2, 17),
            "morningStiffness": f"{random.randint(10, 130)}分钟",
            "rf": '阳性' if random.random() > 0.3 else '阴性',
            "ccp": '阳性' if random.random() > 0.4 else '阴性',
            "esr": random.randint(10, 50),
            "crp": random.randint(2, 12),
            "medication": random.choice(['甲氨蝶呤', '来氟米特', '柳氮磺吡啶', '生物制剂']),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_thyroid_data(count=15):
    """生成甲状腺疾病数据"""
    data = []
    start_index = 171

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(25, 60)
        if random.random() > 0.2:
            gender = '女'

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "THYROID",
            "diseaseName": "甲状腺疾病",
            "diseaseType": random.choice(['甲亢', '甲减', '甲状腺结节', '桥本氏病']),
            "tsh": round(random.uniform(0.5, 10.5), 2),
            "ft3": round(random.uniform(2.0, 7.0), 2),
            "ft4": round(random.uniform(8.0, 12.0), 2),
            "t3": round(random.uniform(1.0, 4.0), 2),
            "t4": round(random.uniform(50.0, 60.0), 1),
            "noduleSize": round(random.uniform(5.0, 25.0), 1),
            "tirads": random.choice(['TI-RADS 3类', 'TI-RADS 4A类', 'TI-RADS 4B类', 'TI-RADS 4C类', '无']),
            "autoantibodies": random.random() > 0.5,
            "medication": random.choice(['左甲状腺素', '甲巯咪唑', '丙硫氧嘧啶', '无需用药']),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def generate_kidney_data(count=15):
    """生成慢性肾脏病数据"""
    data = []
    start_index = 186

    for i in range(count):
        patient_id = generate_patient_id(start_index + i)
        patient_name, gender = generate_patient_name()
        age = random.randint(40, 70)

        record = {
            "patientId": patient_id,
            "patientName": patient_name,
            "age": age,
            "gender": gender,
            "diseaseCode": "CKD",
            "diseaseName": "慢性肾脏病",
            "egfr": random.randint(5, 90),
            "creatinine": round(random.uniform(0.8, 5.8), 2),
            "urea": random.randint(5, 20),
            "proteinuria": random.choice(['阴性', '+', '++', '+++']),
            "ckdStage": random.choice(['1期', '2期', '3a期', '3b期', '4期', '5期']),
            "bloodPressure": f"{random.randint(110, 130)}/{random.randint(70, 90)}",
            "hemoglobin": random.randint(90, 130),
            "dialysis": random.random() > 0.8,
            "dialysisType": random.choice(['血液透析', '腹膜透析', '无']),
            "primaryCause": random.choice(['糖尿病肾病', '高血压肾病', '慢性肾小球肾炎', '原因不明']),
            "createTime": generate_timestamp(),
            "updateTime": generate_timestamp()
        }
        data.append(record)

    return data

def save_json(data, filepath):
    """保存JSON文件"""
    with open(filepath, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
    print(f"[OK] Generated: {filepath} ({len(data)} records)")

def main():
    """主函数"""
    base_path = "E:\\appData\\health-manager-system\\mock\\chronic-disease"

    # 生成所有专病数据
    diseases = [
        ('gout.json', generate_gout_data, 15),
        ('asthma.json', generate_asthma_data, 15),
        ('chronic-bronchitis.json', generate_chronic_bronchitis_data, 10),
        ('cor-pulmonale.json', generate_cor_pulmonale_data, 15),
        ('pulmonary-embolism.json', generate_pulmonary_embolism_data, 10),
        ('hepatitis-b.json', generate_hepatitis_b_data, 15),
        ('osteoporosis.json', generate_osteoporosis_data, 15),
        ('rheumatoid-arthritis.json', generate_rheumatoid_arthritis_data, 15),
        ('thyroid.json', generate_thyroid_data, 15),
        ('kidney.json', generate_kidney_data, 15),
    ]

    print("Starting to generate disease mock data...\n")

    for filename, generator, count in diseases:
        filepath = f"{base_path}\\{filename}"
        data = generator(count)
        save_json(data, filepath)

    print("\n[OK] All data generation completed!")
    print(f"[OK] Generated 10 disease JSON files")
    print(f"[OK] Total 145 patient records")

if __name__ == "__main__":
    main()
