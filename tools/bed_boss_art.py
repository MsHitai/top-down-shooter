"""Hand-pixelled Under the Bed residents, on the campaign's 64 px boss grid."""
from PIL import Image, ImageDraw

PARTS = ("DUST_BUNNY", "BED_MONSTER", "SOCK_NINJA", "YARN_HYDRA", "WIND_UP_GENERAL", "LINT_REGENT",
         "DUST_DEVIL", "VACUUM", "DOMINO_REX", "JACK_IN_THE_BOX", "CLAW", "QUEEN_OF_CARDS")
SIZE = 64
INK = "#34283e"
MILK = "#fff0d1"


class Canvas:
    def __init__(self):
        self.body = Image.new("RGBA", (SIZE, SIZE))
        self.eyes = Image.new("RGBA", self.body.size)
        self.d = ImageDraw.Draw(self.body)

    def shape(self, points, color, edge=INK):
        self.d.polygon(points, fill=color, outline=edge)

    def oval(self, box, color, edge=INK):
        self.d.ellipse(box, fill=color, outline=edge)

    def line(self, points, color, width=1):
        self.d.line(points, fill=color, width=width)

    def eye(self, x, y, w=5, h=6):
        self.oval((x, y, x+w, y+h), MILK)
        ImageDraw.Draw(self.eyes).rectangle((x+w//2, y+2, x+w//2+1, y+h-1), fill=INK)


def bed_monster(c, pose):
    taut = pose > 0
    violet, lilac, light = "#847397", "#bcaad0", "#e3d3e2"
    for x in (12, 39):
        c.shape([(x+2,44),(x+11,44),(x+15,55),(x+14,59),(x,59),(x-2,56)], "#655074")
        c.shape([(x,58),(x+3,54),(x+5,58)], MILK)
    left, right, hem = (3,60,48) if taut else (9,54,53)
    # The hands hold the corners from underneath the fabric.
    for x in (left,right):
        c.oval((x-3,hem-6,x+3,hem+2), "#805777")
    shoulder = [(left+2,25),(5,16),(8,13),(13,15),(17,22)] if not taut else [(left+2,35),(13,28)]
    far_shoulder = [(46,23),(52,14),(58,15),(57,20),(52,27)] if not taut else [(51,30)]
    c.shape([(left,hem),*shoulder,(17,21),(20,12),(26,7),(35,6),(42,10),
             (45,17),*far_shoulder,(right-4,35),(right,hem),
             (42,hem if taut else 51),(32,hem if taut else 56),(23,hem if taut else 50)], lilac)
    c.shape([(19,21),(22,13),(28,9),(35,8),(40,11),(31,12),(26,19)], light,None)
    c.shape([(left+2,hem-1),(20,31),(18,42),(24,35),(21,hem-3)],violet,None)
    c.shape([(32,hem-1),(38,34),(42,29),(40,39),(right-2,hem-1),(44,hem-3)],violet,None)
    c.line([(left+3,hem-2),(20,hem-4),(30,hem-2),(right-3,hem-2)],light)
    c.eye(25,19,5,9)
    c.eye(35,18,5,8)
    c.line([(37,33),(40,31),(44,31)],INK,2)
    c.shape([(40,32),(44,31),(44,35),(42,36)],"#df8b9e")
    c.line([(37,30),(39,34)],INK)


def sock_ninja(c, pose):
    # The toe stays planted; the cuff sinks into the heel before the dash.
    cuff = (0,12,3,3)[pose]
    front = 61 if pose == 2 else 55
    plum, grape, lilac = "#6a517e", "#9980ac", "#c7adcc"
    def upper(points):
        return [(x,y+cuff) for x,y in points]
    c.line(upper([(5,7),(42,30)]),INK,4)
    c.line(upper([(5,7),(42,30)]),"#d79860",2)
    c.oval((2,4+cuff,8,10+cuff),"#edba79")
    c.shape(upper([(24,14),(12,13),(6,16),(14,18),(9,23),(22,20)]),plum)
    c.shape([(20,19+cuff),(40,18+cuff),(38,32+cuff),(36,39+cuff//2),
             (40,44),(front-4,43),(front+1,46),(front+2,51),(front-2,56),(43,58),
             (30,57),(20,54),(11,52),(8,48),(9,42),(15,38),(18,32+cuff//2)],grape)
    c.shape([(20,34+cuff//2),(25,36+cuff//2),(23,40+cuff//2),(21,45),(16,46),(17,41)],lilac,None)
    c.shape([(10,44),(15,39),(20,40),(23,46),(19,52),(12,50)],plum,None)
    c.shape([(20,49),(31,52),(front-4,51),(front+1,48),(front,53),(front-3,55),(42,57),(30,55)],plum,None)
    c.shape([(front-10,45),(front-4,44),(front,46),(front+1,50),(front-3,53),(front-8,52)],"#e5ae8c")
    c.line([(front-10,45),(front-8,48),(front-11,49),(front-8,52)],INK)
    for y in (27,32):
        c.line(upper([(18,y+1),(26,y+3),(37,y)]),lilac,2)
    c.shape(upper([(16,11),(23,9),(40,9),(43,12),(40,24),(22,26),(15,22)]),plum)
    c.line(upper([(17,12),(25,11),(39,11)]),lilac,2)
    for x in (19,23,27,31,35):
        c.line(upper([(x,12),(x-1,15)]),grape)
    c.shape(upper([(19,17),(29,19),(40,15),(38,21),(29,23),(21,21)]),MILK)
    c.line(upper([(29,19),(29,22)]),plum,2)
    eyes = ImageDraw.Draw(c.eyes)
    for x,y in ((25,19),(35,18)):
        eyes.line(upper([(x,y),(x,y+2)]), fill=INK,width=2)


def dust_bunny(c, pose):
    mauve, dark, fluff, pink = "#a599ad", "#73687f", "#c9bec8", "#e6a8af"
    ears = [[(18,29),(8,12),(9,4),(14,3),(21,9),(25,24)],
            [(34,23),(40,8),(51,6),(52,10),(45,13),(42,27)]]
    if pose:
        ears = [[(18,30),(3,24),(1,18),(6,16),(16,20),(25,26)],
                [(35,26),(49,16),(60,17),(57,22),(45,25),(43,31)]]
    for ear in ears:
        c.shape(ear,mauve)
        c.line([ear[1],ear[4],ear[5]],pink,2)
    a,b = ears[0][3],ears[1][2]
    c.line([a,(29,17 if not pose else 25),b],"#b9afc2")
    c.line([(a[0]+4,a[1]+5),(30,20 if not pose else 28),(b[0]-4,b[1]+3)],"#b9afc2")
    c.line([(26,14 if not pose else 24),(28,20 if not pose else 28)],"#b9afc2")
    c.shape([(7,47),(4,42),(8,32),(15,30),(17,24),(28,20),(33,23),
             (41,21),(49,27),(49,31),(56,33),(60,40),(57,48),(52,50),
             (48,56),(39,59),(27,57),(20,59),(12,55)],mauve)
    c.shape([(7,44),(14,47),(22,46),(27,50),(38,49),(44,44),(52,46),
             (58,40),(56,48),(49,54),(39,57),(21,56),(13,52)],dark,None)
    c.shape([(13,33),(18,26),(27,23),(31,25),(24,26),(21,31)],fluff,None)
    c.eye(22,31)
    c.eye(36,31)
    c.line([(21,30),(28,33)],INK,2)
    c.line([(35,33),(43,29)],INK,2)
    spread = 5 if pose else 0
    for x in (20-spread,38+spread):
        c.oval((x-6-spread,37-spread,x+7+spread,47+spread),fluff)
        c.line([(x-4,41-spread),(x,39-spread)],"#e8d9d3",2)
    c.shape([(27,37),(35,37),(32,41),(30,41)],pink)
    c.shape([(29,42),(33,42),(32,46),(30,46)],MILK)
    for x in (15,36):
        c.oval((x,53,x+13,60),dark)
        c.line([(x+3,56),(x+8,55)],pink,2)


def yarn_hydra(c, pose):
    berry, shadow, rose = "#c95879", "#86435f", "#f098a8"
    heads = [(15,21),(31,34),(48,19)]
    for i,(x,y) in enumerate(heads):
        if pose == i+1:
            heads[i] = (x,y-5)
        elif pose:
            heads[i] = (x+(1 if i < pose-1 else -1)*2,y+1)
    for i,(x,y) in enumerate(heads):
        root = 21+i*10
        path = [(root,50),(x+2,42),(x,y+4)]
        c.line(path,INK,8)
        c.line(path,berry,6)
        for offset in (10,16):
            c.line([(x-1,y+offset),(x+2,y+offset-2)],rose,2)
    c.shape([(6,54),(10,47),(18,43),(29,44),(34,42),(43,44),(51,44),
             (58,50),(59,55),(54,59),(41,60),(28,58),(16,60),(7,58)],shadow)
    for x,y in ((15,51),(29,50),(44,51)):
        c.shape([(x-5,y),(x,y-5),(x+6,y),(x,y+6)],rose)
        c.oval((x-2,y-2,x+2,y+2),berry)
    for i,(x,y) in enumerate(heads):
        c.oval((x-9,y-8,x+8,y+8),berry)
        c.line([(x-7,y-3),(x-3,y-6),(x+2,y-7)],rose,2)
        c.line([(x-6,y+4),(x-2,y+6),(x+5,y+4)],shadow,2)
        c.eye(x-4,y-3,4,5)
        c.eye(x+1,y-4,4,5)
        if pose == i+1:
            c.oval((x-1,y+2,x+4,y+6),INK)
    c.line([(x+2,y+4) for x,y in heads],MILK)


def wind_up_general(c, pose):
    red, wine, brass, gold = "#b85651", "#803e4a", "#cd9150", "#ffda81"
    # Rotate the key edge-on and then broadside before the boot comes down.
    c.line([(11,32),(24,34)],INK,5)
    c.line([(11,32),(24,34)],brass,3)
    span = (7,3,8,8)[pose]
    for direction in (-1,1):
        y = 32+direction*span
        c.oval((3,y-5,15,y+4),gold)
        c.oval((7,y-2,11,y+1),INK)
    c.line([(10,32-span),(10,32+span)],brass,3)
    c.shape([(22,45),(30,45),(29,55),(33,57),(32,60),(18,60),(18,57),(22,54)],"#565366")
    boot_y = (48,42,56,56)[pose]
    c.shape([(35,45),(43,44),(47,boot_y),(53,boot_y-2),(56,boot_y+2),
             (52,boot_y+6),(45,boot_y+7),(36,52)],"#565366")
    c.line([(48,boot_y+4),(54,boot_y)],"#b2a5ac",2)
    c.shape([(19,30),(25,26),(39,25),(45,29),(46,43),(41,50),(20,50),(16,46)],red)
    c.shape([(18,41),(24,45),(39,45),(44,41),(41,48),(20,48)],wine,None)
    c.line([(19,47),(40,47)],brass,2)
    c.shape([(26,29),(31,30),(33,35),(27,36)],"#6b879f")
    c.shape([(26,34),(31,33),(34,37),(30,41),(25,39)],gold)
    c.oval((23,12,45,32),"#deb488")
    c.eye(32,15,4,6)
    c.eye(39,15,4,6)
    c.shape([(25,23),(30,25),(35,22),(39,24),(43,21),(49,21),
             (46,26),(41,28),(36,26),(31,29),(26,28)],INK)
    c.shape([(18,14),(20,8),(34,3),(42,4),(45,9),(46,12),(49,14),(36,17),(22,18)],red)
    c.line([(21,14),(41,9)],gold,2)
    c.shape([(30,15),(45,10),(49,13),(44,16),(34,18)],INK)
    c.shape([(18,30),(13,31),(12,39),(17,44),(22,41),(20,37),(23,32)],red)
    c.line([(15,31),(20,30)],gold,3)
    # The toy salutes with a mitten on a bent tin arm.
    c.shape([(42,30),(47,31),(50,28),(49,24),(52,21),(55,23),(56,29),
             (52,36),(47,40),(43,39)],red)
    c.oval((49,20,55,26),"#deb488")
    c.line([(48,29),(54,32)],gold,2)
    c.shape([(20,33),(23,32),(23,41),(20,39)],"#db7864",None)


def button(c, x, y, r, color):
    c.oval((x-r,y-r,x+r,y+r),color)
    c.d.point([(x-1,y),(x+1,y)],fill=INK)


def lint_regent(c, pose):
    ash, shade, pale, pink = "#9b92a6", "#70677e", "#d2c6cb", "#d97f99"
    c.shape([(2,53),(8,50),(53,50),(62,54),(58,61),(6,61)],"#676675")
    c.line([(6,56),(58,56)],"#b6aeb5",2)
    c.line([(25,58),(39,58)],INK,2)
    c.shape([(4,53),(10,46),(12,37),(21,32),(21,24),(27,17),(39,17),
             (45,23),(45,31),(51,36),(53,44),(61,53),(55,55),(43,54),
             (34,56),(24,54),(14,56)],ash)
    c.shape([(6,52),(15,45),(17,38),(21,35),(20,45),(16,52)],shade,None)
    c.shape([(36,53),(44,43),(46,34),(51,39),(52,47),(58,52)],shade,None)
    c.shape([(11,48),(14,40),(20,36),(19,39),(16,41),(15,47)],pale,None)
    c.shape([(36,53),(44,45),(47,45),(44,50)],"#baabb9",None)
    c.shape([(19,36),(23,33),(49,48),(47,52)],pink)
    c.eye(26,25,5,5)
    c.eye(36,24,5,5)
    c.line([(24,23),(31,25),(39,23),(43,23)],shade,3)
    c.shape([(24,31),(31,33),(34,31),(38,33),(44,30),(42,37),(37,36),(32,42),(30,37),(26,37)],pale)
    c.shape([(19,11),(26,15),(29,4),(34,13),(43,7),(48,10),(43,12),
             (41,20),(22,22)],"#cc965e")
    c.line([(23,19),(40,17)],"#f4cb86",2)
    button(c,32,16,3,MILK)
    c.line([(10,49),(6,25)],INK,4)
    c.line([(10,49),(6,25)],"#ce9b6c",2)
    button(c,6,23,5,MILK)
    x,y = (57,33) if pose else (48,43)
    c.line([(23,38),(35,37 if pose else 45),(x,y)],INK,2)
    for bx,by in ((24,38),(32,37 if pose else 44),(40,36 if pose else 45),(x-3,y+1)):
        button(c,bx,by,2,"#e6bd91")
    c.oval((x-2,y-3,x+3,y+2),pale)


GOLD, RED, BLUE, NIGHT = "#ffbe49", "#e9495e", "#57c6da", "#51456f"


def dust_devil(c, pose):
    for i in range(7):
        y = 55 - 6*i
        x = 30 + (i*3 + pose*4) % 11 - 5
        w = 5 + i*3
        c.oval((x-w,y-7,x+w,y+3), "#b0665c")
        c.oval((x-w+2,y-7,x+w-1,y), "#eda25b", None)
        c.line([(x-w+4,y-4),(x,y-6),(x+w-7,y-5)], "#ffe093", 2)
    for x,s in [(18,-1),(44,1)]:
        c.shape([(x-6,17),(x+s*11,5),(x+6,19)],RED)
        c.line([(x,13),(x+s*7,9)],GOLD)
    c.eye(21,19,9,10)
    c.eye(33,19,9,10)
    c.line([(18,17),(30,22),(35,22),(45,16)],INK,3)
    c.oval((28,32,38,36+pose*2), INK)
    for x,y in [(8,38),(53,31),(12,53),(49,47)]:
        c.oval((x-3,y-2,x+3,y+2),GOLD)
        c.line([(x-5,y+4),(x,y+5)], MILK)


def vacuum(c, pose):
    c.line([(15,41),(6,32),(7,15),(15,9),(28,10),(33,20)],INK,10)
    c.line([(15,41),(6,32),(7,15),(15,9),(28,10),(33,20)],BLUE,6)
    for y in range(16,33,4):
        c.line([(4,y),(10,y-1)],NIGHT)
    c.oval((10,15,51,54),RED)
    c.oval((14,17,40,31),"#ff9174",None)
    c.line([(12,37),(50,37)],NIGHT,5)
    for x in (20,40):
        c.oval((x-8,43,x+8,59),NIGHT)
        c.oval((x-4,47,x+4,55),BLUE)
    c.eye(23,24,7,9)
    c.eye(32,23,7,9)
    x = 50 + (4 if pose == 1 else 0)
    c.shape([(31,35),(x,29),(x,49),(31,42)],BLUE)
    c.oval((x-6,27,x+6,51),GOLD)
    c.oval((x-4,30,x+4,48),INK)
    if pose == 2:
        c.oval((x,34,x+9,43),RED)
        c.oval((x+3,35,x+5,37),MILK,None)


def crown(c,x,y):
    c.shape([(x-10,y),(x-13,y-12),(x-5,y-7),(x,y-15),(x+5,y-7),(x+13,y-12),(x+10,y)],GOLD)
    c.line([(x-9,y-2),(x+9,y-2)],MILK)
    c.oval((x-2,y-8,x+2,y-4),RED)


def domino_rex(c, pose):
    c.shape([(28,49),(12,50),(3,35),(16,40),(22,28),(42,28),(44,51)],NIGHT)
    for x in (16,34):
        c.d.rounded_rectangle((x,42,x+13,59),3,fill=MILK,outline=INK,width=2)
        for y in (46,54):
            c.oval((x+5,y-1,x+8,y+2),INK)
    y = 18 - pose*2
    c.d.rounded_rectangle((18,y,57,y+21),4,fill=MILK,outline=INK,width=2)
    c.line([(39,y+2),(39,y+20)],INK,2)
    for x,k in [(43,5),(51,5),(47,11),(43,16),(51,16)]:
        c.oval((x-1,y+k-1,x+1,y+k+1),INK)
    c.eye(26,y+6,9,10)
    c.line([(22,y+3),(36,y+8)],RED,3)
    crown(c,28,y+1)
    c.shape([(28,39),(55,39),(51,46),(35,46)],RED)
    for x in range(31,55,7):
        c.shape([(x,y+21),(x+6,y+21),(x+3,y+26)],MILK)


def jack(c, pose):
    if pose != 3:
        y = (17,30,12)[pose]
        for j in range(41,y+3,-5):
            c.oval((23,j-5,41,j+3),NIGHT)
            c.line([(25,j-3),(38,j-5)],BLUE,2)
        c.shape([(13,y),(4,y+1),(11,y-10),(24,y-12),(32,y-6),(43,y-11),(53,y-9),(59,y+2),(44,y-1),(41,y+11),(21,y+12)],RED)
        for x in (6,57):
            c.oval((x-3,y-1,x+3,y+5),GOLD)
        c.oval((17,y-5,47,y+17),MILK)
        c.eye(23,y,5,7)
        c.eye(36,y,5,7)
        c.line([(22,y+9),(28,y+13),(37,y+13),(42,y+8)],INK,2)
        c.oval((28,y+4,36,y+11),RED)
    c.d.rectangle((12,40,52,59),fill=NIGHT,outline=INK,width=2)
    for x in (14,25,36,47):
        c.d.rectangle((x,41,x+3,57),fill=BLUE)
    c.d.rectangle((10,37,54,42),fill=RED,outline=INK)
    c.shape([(32,41),(40,49),(32,57),(24,49)],GOLD)
    c.line([(52,50),(58,50),(58,43 if pose == 1 else 54)],INK,3)
    y = 43 if pose == 1 else 54
    c.oval((55,y-3,61,y+3),GOLD)


def claw(c, pose):
    c.line([(32,3),(32,20)],INK,7)
    for y in range(4,17,4):
        c.line([(30,y),(34,y)],BLUE,2)
    for s in (-1,1):
        reach = (24,28,17)[min(pose,2)]
        x = 32 + s*reach
        c.shape([(32+s*12,23),(x,35),(x,47),(32+s*12,58),(x-s*6,44),(x-s*8,38),(32+s*9,33)],BLUE)
        c.oval((x-4,35,x+4,43),GOLD)
        c.line([(x,44),(32+s*14,55)],MILK,2)
    c.d.rounded_rectangle((13,13,51,36),7,fill=GOLD,outline=INK,width=2)
    c.line([(19,17),(43,17)],MILK,2)
    c.d.rounded_rectangle((17,20,47,33),5,fill=NIGHT,outline=INK)
    c.eye(22,22,7,8)
    c.eye(35,22,7,8)
    c.shape([(27,36),(32,47),(37,36)],RED)


def queen(c, pose):
    for s in (-1,1):
        for i in range(3):
            x = 32 + s*(25-i*6)
            y = 27 - i*6 + (6 if pose == 1 else 0)
            c.shape([(32,55),(x-s*10,y-5),(x+s*5,y),(32+s*19,54)],MILK)
            c.shape([(x,y+1),(x+3,y+6),(x,y+11),(x-3,y+6)],RED if i%2 == 0 else INK)
    c.shape([(26,27),(38,27),(52,58),(12,58)],RED)
    c.shape([(32,34),(40,48),(32,57),(24,48)],GOLD)
    c.oval((17,12,47,37),NIGHT)
    c.oval((21,16,43,35),MILK)
    c.eye(24,22,5,6)
    c.eye(35,22,5,6)
    c.line([(29,30),(32,32),(36,30)],RED,2)
    crown(c,32,17 if pose != 2 else 15)


PAINTERS = dict(zip(PARTS, (dust_bunny, bed_monster, sock_ninja, yarn_hydra, wind_up_general, lint_regent,
                            dust_devil, vacuum, domino_rex, jack, claw, queen)))


def layers(name, pose=0):
    canvas = Canvas()
    PAINTERS[name](canvas, pose)
    return canvas.body, canvas.eyes


def part(name):
    return Image.alpha_composite(*layers(name))


def generate(directory):
    # Each pose block has four character rows, then their matching pupil masks.
    sheet = Image.new("RGBA", (3*SIZE, 4*8*SIZE))
    for pose in range(4):
        for i,name in enumerate(PARTS):
            body, eyes = layers(name, pose)
            x, y = i%3*SIZE, (8*pose+i//3)*SIZE
            sheet.paste(body,(x,y))
            sheet.paste(eyes,(x,y+4*SIZE))
    sheet.save(directory / "boss_under_bed.png")
