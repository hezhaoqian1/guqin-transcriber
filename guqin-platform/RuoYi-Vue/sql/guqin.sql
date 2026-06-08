-- ----------------------------
-- 古琴曲目表
-- ----------------------------
drop table if exists guqin_piece;
create table guqin_piece (
  piece_id        bigint(20)      not null auto_increment    comment '曲目ID',
  title           varchar(100)    not null                   comment '曲目名称',
  dynasty         varchar(50)     default ''                 comment '朝代',
  author          varchar(100)    default ''                 comment '作者',
  tuning          varchar(50)     default ''                 comment '定弦',
  category        varchar(50)     default ''                 comment '分类',
  difficulty      int(1)          default 1                  comment '难度(1-5)',
  duration        varchar(20)     default ''                 comment '时长',
  description     text                                       comment '曲目简介',
  tags            varchar(500)    default ''                 comment '标签(逗号分隔)',
  cover_color     varchar(20)     default '#DEB887'          comment '封面颜色',
  audio_url       varchar(500)    default ''                 comment '示范音频URL',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag        char(1)         default '0'                comment '删除标志（0存在 2删除）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (piece_id)
) engine=innodb auto_increment=100 comment = '古琴曲目表';

-- ----------------------------
-- 古琴曲目版本表
-- ----------------------------
drop table if exists guqin_piece_version;
create table guqin_piece_version (
  version_id      bigint(20)      not null auto_increment    comment '版本ID',
  piece_id        bigint(20)      not null                   comment '曲目ID',
  version_name    varchar(200)    not null                   comment '版本名称',
  school          varchar(50)     default ''                 comment '琴派',
  publish_year    varchar(20)     default ''                 comment '出版年份',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  primary key (version_id)
) engine=innodb auto_increment=100 comment = '古琴曲目版本表';

-- ----------------------------
-- 琴派表
-- ----------------------------
drop table if exists guqin_school;
create table guqin_school (
  school_id       bigint(20)      not null auto_increment    comment '琴派ID',
  name            varchar(50)     not null                   comment '琴派名称',
  region          varchar(100)    default ''                 comment '地区',
  founder         varchar(100)    default ''                 comment '创始人',
  era             varchar(50)     default ''                 comment '时期',
  style           varchar(500)    default ''                 comment '风格特点',
  representative  varchar(500)    default ''                 comment '代表琴谱',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (school_id)
) engine=innodb auto_increment=100 comment = '琴派表';

-- ----------------------------
-- 指法表
-- ----------------------------
drop table if exists guqin_technique;
create table guqin_technique (
  technique_id    bigint(20)      not null auto_increment    comment '指法ID',
  char_name       varchar(10)     not null                   comment '指法字符',
  hand_type       char(1)         not null                   comment '手型(L左手 R右手)',
  pinyin          varchar(50)     default ''                 comment '拼音',
  finger          varchar(100)    default ''                 comment '手指/部位',
  direction       varchar(20)     default ''                 comment '方向(inward/outward/both/mixed)',
  position        varchar(20)     default ''                 comment '技法类型(press/vibrato/slide/harmonic)',
  description     varchar(500)    default ''                 comment '中文描述',
  english         varchar(200)    default ''                 comment '英文描述',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (technique_id)
) engine=innodb auto_increment=100 comment = '指法表';

-- ----------------------------
-- 定弦表
-- ----------------------------
drop table if exists guqin_tuning;
create table guqin_tuning (
  tuning_id       bigint(20)      not null auto_increment    comment '定弦ID',
  name            varchar(50)     not null                   comment '定弦名称',
  alias           varchar(100)    default ''                 comment '别名',
  description     varchar(500)    default ''                 comment '描述',
  status          char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by       varchar(64)     default ''                 comment '创建者',
  create_time     datetime                                   comment '创建时间',
  update_by       varchar(64)     default ''                 comment '更新者',
  update_time     datetime                                   comment '更新时间',
  remark          varchar(500)    default null               comment '备注',
  primary key (tuning_id)
) engine=innodb auto_increment=100 comment = '定弦表';

-- ----------------------------
-- 定弦弦位表
-- ----------------------------
drop table if exists guqin_tuning_string;
create table guqin_tuning_string (
  id              bigint(20)      not null auto_increment    comment 'ID',
  tuning_id       bigint(20)      not null                   comment '定弦ID',
  string_number   int(1)          not null                   comment '弦号(1-7)',
  open_pitch      varchar(10)     default ''                 comment '散音音名(如C3)',
  solfege         varchar(10)     default ''                 comment '唱名(如5)',
  note_name       varchar(10)     default ''                 comment '音名(如C)',
  primary key (id)
) engine=innodb auto_increment=100 comment = '定弦弦位表';

-- ----------------------------
-- 初始数据 - 古琴曲目
-- ----------------------------
insert into guqin_piece values(1, '梅花三弄', '晋', '桓伊（传）', '正调', '花木', 3, '8:00', '相传为东晋桓伊所作笛曲，后改编为琴曲。全曲以梅花为主题，通过三次变奏（三弄）展现梅花在寒风中傲然挺立的姿态。', '经典,初学推荐,泛音', '#E8B4B8', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(2, '流水', '先秦', '伯牙（传）', '正调', '山水', 5, '7:30', '传为伯牙所作，与《高山》同源。管平湖先生演奏版本被收录于旅行者金唱片送往太空。全曲描绘水流从涓涓细流到滔滔江河的壮阔景象。', '经典,世界遗产,滚拂', '#87CEEB', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(3, '阳关三叠', '唐', '根据王维诗改编', '正调', '送别', 2, '5:30', '根据唐代诗人王维《送元二使安西》诗意创作。"劝君更尽一杯酒，西出阳关无故人"，曲调深情感人，三叠反复，表达依依惜别之情。', '初学推荐,唐诗,送别', '#DEB887', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(4, '平沙落雁', '明', '不详', '正调', '自然', 3, '6:30', '最早见于明代《古音正宗》（1634年）。描绘秋天雁群降落沙滩的景象，曲调悠扬流畅，意境高远。是存见琴谱版本最多的琴曲之一。', '经典,版本众多,流畅', '#F5DEB3', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(5, '关山月', '汉', '不详', '正调', '边塞', 1, '3:00', '相传为汉代乐曲，曲调苍凉悲壮，描写戍边将士思乡之情。结构短小，是入门必学曲目之一。', '入门,初学推荐,短小', '#C0C0C0', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(6, '仙翁操', '宋', '不详', '正调', '修身', 1, '2:00', '古琴入门第一课，又名《仙翁吟》。全曲以散音、泛音为主，节奏简明，帮助初学者熟悉基本指法与弦位。', '入门,第一课,散音泛音', '#98FB98', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(7, '酒狂', '魏晋', '阮籍（传）', '正调', '人物', 3, '3:30', '传为魏晋时期"竹林七贤"之一阮籍所作。表现醉酒后佯狂的状态，实际借酒抒发内心对黑暗世道的不满与愤懑。节奏跌宕，极具个性。', '经典,竹林七贤,三拍子', '#DDA0DD', '', '0', '0', 'admin', sysdate(), '', null, null);
insert into guqin_piece values(8, '广陵散', '魏晋', '不详（嵇康传弹）', '慢一三弦', '叙事', 5, '22:00', '中国古琴最著名的大曲之一。嵇康临刑前弹奏此曲，叹"广陵散于今绝矣"。全曲气势磅礴，是现存古琴曲中最长、技法最复杂的作品之一。', '名曲,大曲,嵇康,复杂', '#CD853F', '', '0', '0', 'admin', sysdate(), '', null, null);

-- ----------------------------
-- 初始数据 - 曲目版本
-- ----------------------------
insert into guqin_piece_version values(1, 1, '《琴谱谐声》版', '广陵派', '1820', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(2, 1, '《蕉庵琴谱》版', '虞山派', '1868', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(3, 1, '《琴学入门》版', '川派', '1864', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(4, 2, '《天闻阁琴谱》版', '川派', '1876', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(5, 2, '《神奇秘谱》版', '—', '1425', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(6, 2, '《自远堂琴谱》版', '广陵派', '1802', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(7, 3, '《琴学入门》版', '川派', '1864', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(8, 3, '《琴谱谐声》版', '广陵派', '1820', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(9, 4, '《古音正宗》版', '虞山派', '1634', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(10, 4, '《自远堂琴谱》版', '广陵派', '1802', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(11, 4, '《天闻阁琴谱》版', '川派', '1876', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(12, 4, '《琴学丛书》版', '梅庵派', '1911', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(13, 5, '《梅庵琴谱》版', '梅庵派', '1931', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(14, 6, '通行版', '—', '—', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(15, 7, '《神奇秘谱》版', '—', '1425', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(16, 7, '姚丙炎打谱版', '浙派', '1957', 'admin', sysdate(), '', null);
insert into guqin_piece_version values(17, 8, '《神奇秘谱》版', '—', '1425', 'admin', sysdate(), '', null);

-- ----------------------------
-- 初始数据 - 琴派
-- ----------------------------
insert into guqin_school values(1, '虞山派', '江苏常熟', '严天池', '明末', '清微淡远，博大和平', '《松弦馆琴谱》', '0', 'admin', sysdate(), '', null, null);
insert into guqin_school values(2, '广陵派', '江苏扬州', '徐常遇', '清初', '中正和平，跌宕多变', '《澄鉴堂琴谱》《自远堂琴谱》', '0', 'admin', sysdate(), '', null, null);
insert into guqin_school values(3, '川派', '四川', '张孔山', '清', '躁急奔放，气势宏伟', '《天闻阁琴谱》', '0', 'admin', sysdate(), '', null, null);
insert into guqin_school values(4, '梅庵派', '南京/山东', '王燕卿', '近代', '绮丽缠绵，吟猱丰富', '《梅庵琴谱》', '0', 'admin', sysdate(), '', null, null);
insert into guqin_school values(5, '浙派', '浙江', '郭楚望', '南宋', '质朴刚健，流畅清和', '《神奇秘谱》(朱权编)', '0', 'admin', sysdate(), '', null, null);
insert into guqin_school values(6, '九嶷派', '湖南', '杨宗稷', '近代', '苍劲坚实，气势恢宏', '《琴学丛书》', '0', 'admin', sysdate(), '', null, null);

-- ----------------------------
-- 初始数据 - 指法（右手）
-- ----------------------------
insert into guqin_technique values(1, '擘', 'R', 'bò', '大指向外弹', 'outward', '', '大指向外拨弦，指甲触弦', 'Thumb outward pluck', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(2, '托', 'R', 'tuō', '大指向内弹', 'inward', '', '大指向内拨弦，指肉触弦', 'Thumb inward pluck', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(3, '抹', 'R', 'mǒ', '食指向内弹', 'inward', '', '食指向内拨弦', 'Index finger inward', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(4, '挑', 'R', 'tiāo', '食指向外弹', 'outward', '', '食指向外拨弦', 'Index finger outward', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(5, '勾', 'R', 'gōu', '中指向内弹', 'inward', '', '中指向内拨弦', 'Middle finger inward', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(6, '剔', 'R', 'tī', '中指向外弹', 'outward', '', '中指向外拨弦', 'Middle finger outward', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(7, '打', 'R', 'dǎ', '名指向内弹', 'inward', '', '名指（无名指）向内拨弦', 'Ring finger inward', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(8, '摘', 'R', 'zhāi', '名指向外弹', 'outward', '', '名指向外拨弦', 'Ring finger outward', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(9, '历', 'R', 'lì', '食指连挑数弦', 'outward', '', '食指连续向外快速拨两三根弦', 'Rapid sequential outward pluck', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(10, '撮', 'R', 'cuō', '同时弹两弦', 'both', '', '大指与中指同时弹相隔的两根弦', 'Simultaneous two-string pluck', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(11, '滚', 'R', 'gǔn', '名指连弹', 'inward', '', '名指从外向内连续拨多弦', 'Rolling inward across strings', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(12, '拂', 'R', 'fú', '食指连弹', 'outward', '', '食指从内向外连续拨多弦', 'Sweeping outward across strings', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(13, '轮', 'R', 'lún', '名中食连弹', 'mixed', '', '名指、中指、食指依次向内弹同一弦', 'Tremolo with three fingers', '0', 'admin', sysdate(), '', null, null);

-- ----------------------------
-- 初始数据 - 指法（左手）
-- ----------------------------
insert into guqin_technique values(14, '大', 'L', 'dà', '大指', 'press', '', '大指按弦', 'Thumb press', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(15, '食', 'L', 'shí', '食指', 'press', '', '食指按弦', 'Index press', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(16, '中', 'L', 'zhōng', '中指', 'press', '', '中指按弦', 'Middle press', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(17, '名', 'L', 'míng', '名指', 'press', '', '名指（无名指）按弦', 'Ring press', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(18, '吟', 'L', 'yín', '左手', 'vibrato', '', '左手在徽位做细微往复振动', 'Fine vibrato', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(19, '猱', 'L', 'náo', '左手', 'vibrato', '', '左手在徽位做较大幅度往复振动', 'Wide vibrato', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(20, '绰', 'L', 'chāo', '左手', 'slide', '', '从下方滑向目标音', 'Slide up to note', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(21, '注', 'L', 'zhù', '左手', 'slide', '', '从上方滑向目标音', 'Slide down to note', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(22, '上', 'L', 'shàng', '左手', 'slide', '', '弹后左手向上滑', 'Ascending slide after pluck', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(23, '下', 'L', 'xià', '左手', 'slide', '', '弹后左手向下滑', 'Descending slide after pluck', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(24, '进', 'L', 'jìn', '左手', 'slide', '', '按弦后向岳山方向移动一个音位', 'Shift up one position', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(25, '退', 'L', 'tuì', '左手', 'slide', '', '按弦后向龙龈方向移动一个音位', 'Shift down one position', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(26, '泛', 'L', 'fàn', '左手', 'harmonic', '', '轻触弦面产生泛音', 'Harmonic', '0', 'admin', sysdate(), '', null, null);
insert into guqin_technique values(27, '按', 'L', 'àn', '左手', 'press', '', '指按弦至琴面', 'Press to fingerboard', '0', 'admin', sysdate(), '', null, null);

-- ----------------------------
-- 初始数据 - 定弦
-- ----------------------------
insert into guqin_tuning values(1, '正调', 'F宫调', '', '0', 'admin', sysdate(), '', null, null);
insert into guqin_tuning values(2, '慢三弦', '降B宫调 / 紧五弦', '三弦降低半音至E', '0', 'admin', sysdate(), '', null, null);
insert into guqin_tuning values(3, '慢一三弦', '降E宫调', '一弦、三弦各降半音', '0', 'admin', sysdate(), '', null, null);
insert into guqin_tuning values(4, '紧五弦', 'C宫调', '五弦升高半音至Bb', '0', 'admin', sysdate(), '', null, null);

-- ----------------------------
-- 初始数据 - 定弦弦位
-- ----------------------------
-- 正调
insert into guqin_tuning_string values(1, 1, 1, 'C3', '5', 'C');
insert into guqin_tuning_string values(2, 1, 2, 'D3', '6', 'D');
insert into guqin_tuning_string values(3, 1, 3, 'F3', '1', 'F');
insert into guqin_tuning_string values(4, 1, 4, 'G3', '2', 'G');
insert into guqin_tuning_string values(5, 1, 5, 'A3', '3', 'A');
insert into guqin_tuning_string values(6, 1, 6, 'C4', '5', 'c');
insert into guqin_tuning_string values(7, 1, 7, 'D4', '6', 'd');
-- 慢三弦
insert into guqin_tuning_string values(8, 2, 1, 'C3', '5', 'C');
insert into guqin_tuning_string values(9, 2, 2, 'D3', '6', 'D');
insert into guqin_tuning_string values(10, 2, 3, 'E3', '7', 'E');
insert into guqin_tuning_string values(11, 2, 4, 'G3', '2', 'G');
insert into guqin_tuning_string values(12, 2, 5, 'A3', '3', 'A');
insert into guqin_tuning_string values(13, 2, 6, 'C4', '5', 'c');
insert into guqin_tuning_string values(14, 2, 7, 'D4', '6', 'd');
-- 慢一三弦
insert into guqin_tuning_string values(15, 3, 1, 'B2', '#4', 'B');
insert into guqin_tuning_string values(16, 3, 2, 'D3', '6', 'D');
insert into guqin_tuning_string values(17, 3, 3, 'E3', '7', 'E');
insert into guqin_tuning_string values(18, 3, 4, 'G3', '2', 'G');
insert into guqin_tuning_string values(19, 3, 5, 'A3', '3', 'A');
insert into guqin_tuning_string values(20, 3, 6, 'C4', '5', 'c');
insert into guqin_tuning_string values(21, 3, 7, 'D4', '6', 'd');
-- 紧五弦
insert into guqin_tuning_string values(22, 4, 1, 'C3', '1', 'C');
insert into guqin_tuning_string values(23, 4, 2, 'D3', '2', 'D');
insert into guqin_tuning_string values(24, 4, 3, 'F3', '4', 'F');
insert into guqin_tuning_string values(25, 4, 4, 'G3', '5', 'G');
insert into guqin_tuning_string values(26, 4, 5, 'Bb3', 'b7', 'Bb');
insert into guqin_tuning_string values(27, 4, 6, 'C4', '1', 'c');
insert into guqin_tuning_string values(28, 4, 7, 'D4', '2', 'd');

-- ----------------------------
-- 菜单 SQL
-- ----------------------------
-- 古琴管理一级菜单
insert into sys_menu values('2000', '古琴管理', '0', '4', 'guqin', null, '', '', 1, 0, 'M', '0', '0', '', 'education', 'admin', sysdate(), '', null, '古琴管理目录');

-- 曲目管理
insert into sys_menu values('2001', '曲目管理', '2000', '1', 'piece', 'guqin/piece/index', '', '', 1, 0, 'C', '0', '0', 'guqin:piece:list', 'documentation', 'admin', sysdate(), '', null, '曲目管理菜单');
insert into sys_menu values('2002', '曲目查询', '2001', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:piece:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2003', '曲目新增', '2001', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:piece:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2004', '曲目修改', '2001', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:piece:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2005', '曲目删除', '2001', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:piece:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2006', '曲目导出', '2001', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:piece:export', '#', 'admin', sysdate(), '', null, '');

-- 琴派管理
insert into sys_menu values('2010', '琴派管理', '2000', '2', 'school', 'guqin/school/index', '', '', 1, 0, 'C', '0', '0', 'guqin:school:list', 'tree', 'admin', sysdate(), '', null, '琴派管理菜单');
insert into sys_menu values('2011', '琴派查询', '2010', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:school:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2012', '琴派新增', '2010', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:school:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2013', '琴派修改', '2010', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:school:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2014', '琴派删除', '2010', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:school:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2015', '琴派导出', '2010', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:school:export', '#', 'admin', sysdate(), '', null, '');

-- 指法管理
insert into sys_menu values('2020', '指法管理', '2000', '3', 'technique', 'guqin/technique/index', '', '', 1, 0, 'C', '0', '0', 'guqin:technique:list', 'skill', 'admin', sysdate(), '', null, '指法管理菜单');
insert into sys_menu values('2021', '指法查询', '2020', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:technique:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2022', '指法新增', '2020', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:technique:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2023', '指法修改', '2020', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:technique:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2024', '指法删除', '2020', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:technique:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2025', '指法导出', '2020', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:technique:export', '#', 'admin', sysdate(), '', null, '');

-- 定弦管理
insert into sys_menu values('2030', '定弦管理', '2000', '4', 'tuning', 'guqin/tuning/index', '', '', 1, 0, 'C', '0', '0', 'guqin:tuning:list', 'slider', 'admin', sysdate(), '', null, '定弦管理菜单');
insert into sys_menu values('2031', '定弦查询', '2030', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:tuning:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2032', '定弦新增', '2030', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:tuning:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2033', '定弦修改', '2030', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:tuning:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2034', '定弦删除', '2030', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:tuning:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2035', '定弦导出', '2030', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'guqin:tuning:export', '#', 'admin', sysdate(), '', null, '');

-- ----------------------------
-- 隐藏RuoYi默认后台管理菜单
-- ----------------------------
-- 将系统管理、系统监控、系统工具、若依官网设为隐藏(visible='1')
update sys_menu set visible = '1' where menu_id in (1, 2, 3, 4);
-- 将古琴管理排序改为第1位
update sys_menu set order_num = 1 where menu_id = 2000;
