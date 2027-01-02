import sys,random,math
from PIL import Image,ImageDraw,ImageFilter
def icon(bg,hi,seed):
    S=8;n=32*S;im=Image.new('RGB',(n,n),tuple(c//2 for c in bg));d=ImageDraw.Draw(im);r=random.Random(seed)
    for k in range(26):
        a=r.random()*6.28;c=(n/2+math.cos(a)*n*.25,n/2+math.sin(a)*n*.25);w=r.randint(n//6,n//2);st=r.randint(0,360)
        f=r.uniform(.5,1.1);d.arc([c[0]-w,c[1]-w,c[0]+w,c[1]+w],st,st+r.randint(50,150),fill=tuple(min(255,int(x*f)) for x in (hi if k%4==0 else bg)),width=r.randint(5,14))
    im=im.filter(ImageFilter.GaussianBlur(5))
    L=lambda v:int(v*S)
    sh=Image.new('L',(n,n));e=ImageDraw.Draw(sh)
    e.rounded_rectangle([L(7),L(13.5),L(25),L(27.5)],L(2),fill=230);e.arc([L(9),L(4),L(23),L(21)],180,360,fill=230,width=L(4.6))
    im.paste((10,8,12),(0,0),sh.filter(ImageFilter.GaussianBlur(7)))
    d=ImageDraw.Draw(im)
    d.arc([L(10),L(5),L(22),L(21)],180,360,fill=(196,196,204),width=L(3));d.rectangle([L(10),L(12.5),L(13),L(15)],fill=(160,160,170));d.rectangle([L(19),L(12.5),L(22),L(15)],fill=(160,160,170))
    for y in range(L(14.5),L(26.5)):
        t=(y-L(14.5))/L(12);c=int(222-110*t);d.line([L(8),y,L(24),y],fill=(c,c,min(255,c+8)))
    d.rectangle([L(8),L(14.5),L(24),L(15.3)],fill=(245,245,250))
    d.ellipse([L(14.3),L(17.3),L(17.7),L(20.7)],fill=(24,20,28));d.polygon([(L(15.3),L(19.5)),(L(16.7),L(19.5)),(L(17.3),L(24)),(L(14.7),L(24))],fill=(24,20,28))
    im=im.resize((32,32),Image.LANCZOS)
    e=ImageDraw.Draw(im);e.rectangle([0,0,31,31],outline=tuple(int(c*.75) for c in bg))
    return im.convert('RGBA')
def images():return {'lock_self':icon((176,62,160),(255,170,240),3),'lock_friends':icon((44,140,92),(160,255,200),5)}
if __name__=='__main__':
    a=list(images().values());s=Image.new('RGB',(520,260))
    for i,x in enumerate(a):s.paste(x.convert('RGB').resize((256,256),0),(i*260,0))
    s.save('/tmp/w/art.png')
