#!/usr/bin/env python3
"""Builds app/src/main/assets/diagrams.json and docs/DIAGRAM_COVERAGE_TRACKER.csv.
Canvas is 360x240. `python3 tools/make_diagrams.py --preview DIR` also renders PNGs (needs Pillow)."""
import json, math, csv, sys, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
N,B,G,R,Y,K,P,W="navy","blue","green","red","gold","grey","purple","white"
LB,LG,LR,LY="paleblue","palegreen","palered","palegold"
def L(x1,y1,x2,y2,c=N,w=2): return ["l",x1,y1,x2,y2,c,w]
def A(x1,y1,x2,y2,c=N,w=2): return ["a",x1,y1,x2,y2,c,w]
def O(x,y,rx,ry=None,c=N,f=None,w=2): return ["o",x,y,rx,ry or rx,c,f,w]
def Rc(l,t,r,b,c=N,f=None,w=2): return ["r",l,t,r,b,c,f,w]
def Pl(pts,c=N,w=2,closed=False,f=None): return ["p",[round(v,1) for p in pts for v in p],c,w,closed,f]
def T(x,y,s,c=N,size=11): return ["t",x,y,s,c,size]
def fn(x0,x1,f,n=60): return [(x0+(x1-x0)*i/n, f(x0+(x1-x0)*i/n)) for i in range(n+1)]
def arc(cx,cy,rx,ry,a0,a1,n=30): return [(cx+rx*math.cos(math.radians(a0+(a1-a0)*i/n)), cy+ry*math.sin(math.radians(a0+(a1-a0)*i/n))) for i in range(n+1)]
def axes(x,y): return [A(40,205,335,205),A(40,205,40,18),T(235,224,x,K),T(46,20,y,K)]
def resistor(x1,y1,x2,y2,c=N):
    dx,dy=x2-x1,y2-y1; d=math.hypot(dx,dy); ux,uy=dx/d,dy/d
    pts=[(x1,y1),(x1+dx*.25,y1+dy*.25)]
    for i in range(1,7):
        t=.25+.5*(i-.5)/6; s=6 if i%2 else -6
        pts.append((x1+dx*t-uy*s,y1+dy*t+ux*s))
    pts+= [(x1+dx*.75,y1+dy*.75),(x2,y2)]
    return Pl(pts,c,2)

D=[]
def lesson(id,subject,chapter,title,shapes,parts,summary,neet,trap,q,a,why):
    """parts: (name, explanation, pin_x, pin_y)"""
    D.append(dict(id=id,subject=subject,chapter=chapter,title=title,shapes=shapes,
        labels=[dict(name=n,text=t,x=x,y=y) for n,t,x,y in parts],summary=summary,neet=neet,trap=trap,q=q,a=a,why=why))

# ---------------- BIOLOGY ----------------
lesson("plant","Biology","Cell Structure and Function","Plant cell",
 [Rc(70,25,290,215,G,LG,6),Rc(80,35,280,205,B,W,2),O(200,125,62,58,B,LB),O(115,85,26,26,N,LY),O(110,82,8,8,N,N),
  O(120,170,24,11,G,G),O(250,55,22,10,G,G),O(105,135,15,8,R,LR),L(100,135,110,130,R,1.5),L(110,130,118,139,R,1.5)],
 [("Cell wall","Cellulose ki rigid outer layer; shape aur protection deti hai.",70,120),
  ("Plasma membrane","Selectively permeable boundary; movement regulate karti hai.",180,35),
  ("Nucleus","DNA rakhta hai aur cell activities coordinate karta hai.",134,72),
  ("Chloroplast","Chlorophyll wala plastid; photosynthesis ki site.",150,178),
  ("Central vacuole","Cell sap store karti hai; turgor pressure maintain karne mein help.",222,130),
  ("Mitochondrion","Aerobic respiration aur ATP synthesis.",105,135)],
 "Plant cell eukaryotic hoti hai. Plasma membrane ke bahar cell wall hoti hai, aur mature cell mein ek bada central vacuole cytoplasm ko periphery ki taraf dhakel deta hai.",
 "Cell wall, plastids aur large central vacuole plant cell ko typical animal cell se alag karte hain. Vacuole ki membrane = tonoplast.",
 "Cell wall ko plasma membrane ke andar mat samjho. Plant cell mein mitochondria bhi hote hain, sirf chloroplast nahi.",
 "Vacuole ko gherne wali membrane ka naam kya hai?","Tonoplast","Tonoplast ions ko concentration gradient ke against vacuole mein transport karne mein help karta hai.")
heart=[Pl([(180,218),(130,185),(95,135),(100,95),(130,78),(180,92),(230,78),(260,95),(265,135),(230,185)],R,2,True,LR),
 L(180,92,180,214,N,4),L(104,128,126,128),L(154,128,180,128),L(180,128,206,128),L(234,128,256,128),
 L(126,128,140,142),L(154,128,140,142),L(206,128,220,142),L(234,128,220,142),
 L(45,108,112,108,B,10),A(55,108,100,108,W,2),Pl([(165,160),(165,45),(100,45)],B,8),A(165,110,165,60,W,2),
 Pl([(198,160),(198,35),(250,35),(285,60)],R,8),A(198,110,198,50,W,2),Pl([(315,108),(262,108),(240,108)],R,8),A(300,108,255,108,W,2),
 T(20,232,"Viewer's left = heart ka RIGHT side",K,10)]
lesson("heart","Biology","Body Fluids and Circulation","Human heart and blood flow",heart,
 [("Right atrium","Venae cavae se deoxygenated blood receive karta hai.",122,108),
  ("Right ventricle","Pulmonary artery se blood lungs bhejta hai.",140,170),
  ("Left atrium","Pulmonary veins se oxygenated blood receive karta hai.",228,108),
  ("Left ventricle","Aorta se oxygenated blood body mein pump karta hai; wall sabse moti.",222,170),
  ("Vena cava","Body se deoxygenated blood laati hai.",40,108),
  ("Pulmonary artery","Deoxygenated blood lungs tak le jaati hai.",100,45),
  ("Aorta","Body ki sabse badi artery.",283,58),
  ("Pulmonary vein","Lungs se oxygenated blood laati hai.",316,108),
  ("Interventricular septum","Dono ventricles ko alag karta hai.",180,190)],
 "Heart four-chambered pump hai. Right side lungs ko (pulmonary circulation) aur left side body ko (systemic circulation) blood bhejti hai. Is schematic mein vessels ke raaste simplified hain.",
 "Right AV valve tricuspid, left AV valve bicuspid (mitral). Pulmonary artery aur aorta ke openings par semilunar valves.",
 "Pulmonary artery deoxygenated aur pulmonary vein oxygenated blood le jaati hai. Diagram mein heart ka right side aapke left par dikhta hai.",
 "Left atrium aur left ventricle ke beech kaunsa valve hai?","Bicuspid (mitral) valve","Ye ventricular systole mein blood ko atrium mein wapas jaane se rokta hai.")
lesson("nephron","Biology","Excretory Products and Their Elimination","Nephron",
 [Pl(arc(70,62,30,30,40,320),N,3),O(68,62,17,17,R,LR),Pl([(58,55),(78,60),(60,68),(76,72)],R,2),A(20,40,55,52,R,3),A(58,76,25,98,R,3),
  Pl([(96,66),(110,40),(128,75),(145,45),(160,70),(165,100),(168,205),(180,220),(194,205),(198,85),(212,55),(228,82),(244,55),(260,70),(290,70)],B,5),
  Pl([(290,45),(290,200),(290,228)],G,9),A(290,200,290,235,G,3),L(10,125,350,125,K,1),T(12,120,"CORTEX",K,9),T(12,138,"MEDULLA",K,9)],
 [("Glomerulus","Capillary tuft jahan ultrafiltration hoti hai.",68,62),
  ("Bowman's capsule","Glomerulus ko gherta hai aur filtrate collect karta hai.",70,94),
  ("PCT","Glucose, amino acids aur zyada tar water/salts ka reabsorption.",145,45),
  ("Descending limb","Water permeable; electrolytes ke liye lagbhag impermeable.",166,165),
  ("Ascending limb","Water impermeable; electrolytes bahar jaate hain.",197,165),
  ("DCT","Conditional Na+ aur water reabsorption; secretion.",228,82),
  ("Collecting duct","Urine concentrate karne mein important.",290,160)],
 "Nephron kidney ki structural aur functional unit hai. Filtration ke baad tubule filtrate ko reabsorption aur secretion se badalta hai.",
 "Malpighian body = glomerulus + Bowman's capsule. PCT, DCT aur Malpighian body cortex mein; loop of Henle medulla mein dip karta hai.",
 "Descending aur ascending limb ki permeability ulti yaad mat karo: descending se water, ascending se salt.",
 "Maximum reabsorption nephron ke kis part mein hota hai?","PCT","PCT ki brush-border cuboidal epithelium surface area badhati hai.")
lesson("neuron","Biology","Neural Control and Coordination","Myelinated neuron",
 [O(65,120,32,30,N,LY),O(65,120,10,10,N,N),Pl([(45,97),(25,60),(10,55)],N,3),L(25,60,35,35),Pl([(34,128),(12,135),(5,160)],N,3),L(12,135,3,120),Pl([(50,147),(35,185),(45,205)],N,3),
  L(97,120,310,120,N,4)]+[O(x,120,24,13,Y,LY) for x in (135,192,249)]+[L(310,120,340,85),L(310,120,345,120),L(310,120,340,160),O(343,83,6,6,N,N),O(349,120,6,6,N,N),O(343,163,6,6,N,N),A(130,160,260,160,R,2),T(150,178,"impulse direction",R)],
 [("Dendrites","Signals receive karke cell body ki taraf le jaate hain.",20,58),("Cell body","Nucleus aur Nissl's granules hote hain.",82,100),
  ("Axon","Impulse ko cell body se door le jaata hai.",110,120),("Myelin sheath","Insulating layer; conduction fast karti hai.",192,107),
  ("Node of Ranvier","Do myelin segments ke beech gap.",220,120),("Synaptic knob","Neurotransmitter vesicles hote hain.",345,120)],
 "Neuron nervous system ki structural aur functional unit hai. Myelinated fibre mein impulse node se node jump karta hai (saltatory conduction).",
 "PNS mein myelin Schwann cells banate hain. Myelinated fibres mein conduction tez hota hai.",
 "Nissl's granules cell body aur dendrites mein hote hain, axon mein nahi.",
 "Saltatory conduction kis fibre mein hota hai?","Myelinated nerve fibre","Depolarisation mainly nodes of Ranvier par hota hai.")
lesson("chloroplast","Biology","Photosynthesis","Chloroplast",
 [O(180,120,155,85,G,LG,3),O(180,120,145,76,G,None,1.5)]+[Rc(x,y+i*10,x+42,y+i*10+8,G,G,1) for x,y in ((70,90),(160,110),(248,85)) for i in range(4)]+[L(112,110,160,128,G,3),L(202,128,248,105,G,3),O(130,160,12,9,N,W),O(225,70,5,5,P,P)],
 [("Outer membrane","Envelope ki bahari membrane.",25,120),("Inner membrane","Envelope ki andar wali membrane.",180,44),
  ("Granum","Thylakoids ka stack; light reactions.",91,88),("Stroma lamella","Grana ko jodne wali membrane.",136,119),
  ("Stroma","Fluid matrix; Calvin cycle (dark reactions) yahan.",215,165),("Starch granule","Stored carbohydrate.",130,160)],
 "Chloroplast double membrane-bound organelle hai. Light reaction thylakoid membranes par aur CO2 fixation stroma mein hota hai.",
 "Light reaction: grana/thylakoid. Biosynthetic phase: stroma. RuBisCO stroma mein hota hai.",
 "'Dark reaction' ka matlab ye nahi ki wo sirf andhere mein hoti hai; use light reaction ke ATP aur NADPH chahiye.",
 "Calvin cycle chloroplast mein kahan hota hai?","Stroma","CO2 fixation ke enzymes, including RuBisCO, stroma mein hote hain.")
lesson("mito","Biology","Cell Structure and Function","Mitochondrion",
 [O(180,120,150,80,R,LR,3),Pl([(45,120),(70,70),(95,62),(100,130),(115,62),(160,55),(165,140),(182,55),(230,58),(232,135),(248,62),(285,75),(315,120),(285,170),(262,172),(255,105),(240,178),(185,182),(178,112),(165,182),(115,178),(108,110),(95,172),(70,168)],N,2,True,W),O(140,160,3,3,B,B),O(205,90,9,6,P,None)],
 [("Outer membrane","Smooth boundary.",32,105),("Inner membrane","Selectively permeable; electron transport system yahan.",70,70),
  ("Crista","Inner membrane ke infoldings; surface area badhate hain.",165,125),("Matrix","Krebs cycle ke enzymes; circular DNA aur 70S ribosomes.",210,155),
  ("Intermembrane space","Dono membranes ke beech ka compartment; proton accumulation.",180,48)],
 "Mitochondrion aerobic respiration ki site hai aur double membrane-bound hota hai.",
 "Matrix mein circular DNA, RNA aur 70S ribosomes: semi-autonomous organelle. Krebs cycle matrix mein, ETS inner membrane par.",
 "Glycolysis mitochondrion mein nahi, cytoplasm mein hota hai.",
 "Krebs cycle kahan hota hai?","Mitochondrial matrix","Succinate dehydrogenase inner membrane se juda exception hai.")
def bundles():
    out=[]
    for i in range(8):
        d=i*45+22; a=math.radians(d); at=lambda r:(180+r*math.cos(a),120+r*math.sin(a))
        out+=[O(*at(78),8,8,G,G),O(*at(65),7,7,Y,Y),Pl(arc(180,120,56,56,d-9,d+9,6),R,3),O(*at(45),9,9,B,LB)]
    return out
lesson("dicotstem","Biology","Anatomy of Flowering Plants","Dicot stem (T.S.)",
 [O(180,120,108,108,N,LG,3),O(180,120,95,95,G,None,8),O(180,120,35,35,N,W,1)]+bundles(),
 [("Epidermis","Outermost protective layer, cuticle ke saath.",180,12),("Cortex (hypodermis included)","Epidermis ke andar ke layers.",91,88),
  ("Sclerenchymatous pericycle","Phloem ke bahar semilunar patches.",252,149),("Phloem","Cambium ke bahar ki taraf.",240,96),
  ("Cambium","Xylem aur phloem ke beech; open bundle.",202,172),("Xylem","Inner side; endarch protoxylem.",163,162),("Pith","Central parenchyma.",180,120)],
 "Dicot stem mein vascular bundles ek ring mein hote hain. Har bundle conjoint, open (cambium ke saath) aur endarch hota hai.",
 "Dicot stem: ring arrangement, open bundles, endarch xylem. Monocot stem: scattered, closed bundles.",
 "Stem mein xylem endarch hota hai; root mein exarch. Ye swap mat karna.",
 "Dicot stem ke bundle ko 'open' kyun kehte hain?","Cambium present hota hai","Cambium ki wajah se secondary growth possible hoti hai.")
lesson("flower","Biology","Morphology of Flowering Plants","Flower (longitudinal section)",
 [L(180,232,180,190,G,8),O(180,185,45,12,G,LG),Pl([(145,180),(70,110),(75,50),(140,120),(165,175)],R,2,True,LR),Pl([(215,180),(290,110),(285,50),(220,120),(195,175)],R,2,True,LR),
  Pl([(140,188),(85,180),(75,155),(150,175)],G,2,True,LG),Pl([(220,188),(275,180),(285,155),(210,175)],G,2,True,LG),
  L(160,175,120,70,N,2),O(118,62,8,14,Y,Y),L(200,175,240,70,N,2),O(242,62,8,14,Y,Y),
  O(180,160,20,28,N,LY),O(180,165,5,7,N,W),L(180,132,180,65,N,4),O(180,60,12,7,N,N)],
 [("Stigma","Pollen receive karta hai.",180,46),("Style","Stigma ko ovary se jodta hai.",180,100),("Ovary","Ovules rakhti hai; fertilisation ke baad fruit.",203,152),
  ("Ovule","Fertilisation ke baad seed banta hai.",180,166),("Anther","Pollen grains banata hai.",118,48),("Filament","Anther ko support karta hai.",137,115),
  ("Petal","Corolla ka unit; pollinators attract karta hai.",272,80),("Sepal","Calyx ka unit; bud protect karta hai.",88,166),("Thalamus","Jis par floral whorls lagte hain.",215,190)],
 "Flower ke chaar whorls: calyx, corolla, androecium aur gynoecium.",
 "Stamen = anther + filament. Carpel = stigma + style + ovary. Yahan superior ovary (hypogynous) dikhayi gayi hai.",
 "Ovary se fruit aur ovule se seed banta hai; dono ko ulta mat karo.",
 "Fertilisation ke baad ovule kya banta hai?","Seed","Ovary wall fruit wall (pericarp) banati hai.")
lesson("sperm","Biology","Human Reproduction","Human sperm",
 [O(85,120,42,30,N,LY,2),O(95,120,25,20,N,P),Pl(arc(85,120,42,30,110,250),R,6),Rc(127,111,137,129,N,W),Rc(137,108,200,132,N,LG)]+[L(x,110,x+6,130,G,3) for x in range(142,196,11)]+[Pl(fn(200,345,lambda x:120+14*math.sin((x-200)/22)),N,3)],
 [("Acrosome","Enzymes jo ovum mein entry mein help karte hain.",43,120),("Nucleus","Haploid genetic material.",95,120),("Neck","Head aur middle piece ko jodta hai.",132,100),
  ("Middle piece","Mitochondria; motility ke liye energy.",170,120),("Tail","Movement karta hai.",290,120)],
 "Mature sperm mein head, neck, middle piece aur tail hote hain, poora plasma membrane se ghira.",
 "Acrosome Golgi apparatus se banta hai. Middle piece ke mitochondria motility ke liye ATP dete hain.",
 "Sertoli cells sperm ko nutrition dete hain; testosterone Leydig cells se aata hai.",
 "Sperm ko energy mainly kis part se milti hai?","Middle piece","Yahan bahut mitochondria packed hote hain.")
lesson("embryosac","Biology","Reproduction","Mature embryo sac (angiosperm)",
 [O(180,120,75,108,N,LY,3),O(150,43,11,14,B,LB),O(180,30,11,14,B,LB),O(210,43,11,14,B,LB),O(168,110,9,9,R,R),O(192,110,9,9,R,R),
  O(155,195,12,22,G,LG),O(205,195,12,22,G,LG),O(180,188,18,26,P,W),O(180,182,7,7,P,P),T(90,235,"micropylar end at bottom",K,10)],
 [("Antipodals (3)","Chalazal end par teen cells.",210,28),("Polar nuclei (2)","Central cell mein; fusion ke baad PEN banata hai.",180,110),
  ("Central cell","Sabse bada cell.",135,135),("Synergids (2)","Filiform apparatus pollen tube ko guide karta hai.",145,195),("Egg cell","Sperm se fuse hokar zygote.",180,195)],
 "Typical angiosperm embryo sac 7-celled aur 8-nucleate hota hai.",
 "Megaspore mother cell meiosis karta hai; ek functional megaspore se teen mitotic divisions se embryo sac (monosporic).",
 "7 cells, 8 nuclei: central cell mein 2 nuclei hain.",
 "Filiform apparatus kis cell mein hota hai?","Synergids","Ye pollen tube ko synergid mein guide karta hai.")
fork=[Pl([(20,90),(150,90),(330,25)],B,5),Pl([(20,150),(150,150),(330,215)],B,5),
 A(315,45,190,92,R,4),A(190,155,225,168,R,4),A(250,177,285,190,R,4),
 T(10,82,"parental duplex",K,10),T(334,22,"3'",N),T(334,228,"5'",N),O(155,120,14,28,P,LR),A(120,120,70,120,K,2)]+[L(x,92,x,148,K,1) for x in range(30,140,15)]
lesson("replication","Biology","Molecular Basis of Inheritance","DNA replication fork",fork,
 [("Helicase","Double helix ko kholta hai.",155,120),("Leading strand","Fork ki taraf continuous synthesis (5'→3').",255,68),
  ("Okazaki fragments","Lagging strand par chhote pieces.",258,180),("Template strand","Jiske complement par naya strand banta hai.",300,36),("Parental DNA","Abhi unwind nahi hua part.",60,90)],
 "Replication semi-conservative hai. DNA polymerase sirf 5'→3' direction mein jodta hai, isliye ek strand continuous aur doosra discontinuous banta hai. Fork yahan left ki taraf badh raha hai.",
 "Meselson aur Stahl ne 15N use karke semi-conservative replication dikhaya. DNA ligase fragments jodta hai.",
 "DNA polymerase naya chain khud shuru nahi karta; RNA primer chahiye.",
 "Okazaki fragments ko kaunsa enzyme jodta hai?","DNA ligase","Ligase phosphodiester bond bana kar nick seal karta hai.")
lesson("lac","Biology","Molecular Basis of Inheritance","lac operon (inducer present)",
 [L(10,70,350,70,N,3)]+[Rc(a,55,b,85,c,f) for a,b,c,f in ((12,52,P,LR),(66,100,Y,LY),(104,134,R,LR),(142,210,B,LB),(214,268,B,LB),(272,320,B,LB))]+
 [T(24,74,"i"),T(78,74,"p"),T(115,74,"o"),T(170,74,"z"),T(236,74,"y"),T(291,74,"a"),A(32,88,32,135,P),O(32,150,16,13,P,LR),O(85,190,11,11,G,G),A(75,180,45,160,G),
  A(176,88,176,145,B),A(241,88,241,145,B),A(296,88,296,145,B),A(105,40,330,40,K),T(180,32,"transcription",K,10)],
 [("Regulator gene i","Repressor banata hai.",32,55),("Promoter","RNA polymerase yahan bind karti hai.",83,55),("Operator","Repressor ki binding site.",119,55),
  ("lacZ","β-galactosidase.",176,160),("lacY","Permease.",241,160),("lacA","Transacetylase.",296,160),("Repressor","Operator se bind karke transcription rokta hai.",32,166),("Inducer","Lactose/allolactose repressor ko inactivate karta hai.",85,205)],
 "Inducer present ho to repressor operator se bind nahi kar pata aur z, y, a genes ek polycistronic mRNA mein transcribe hote hain.",
 "lac operon negative regulation ka classic example hai. i gene ka 'i' inhibitor se aata hai, inducer se nahi.",
 "Inducer repressor se bind karta hai, operator se nahi.",
 "lacY kya code karta hai?","Permease","Permease β-galactosides ke liye cell permeability badhata hai.")
lesson("antibody","Biology","Biology and Human Welfare","Antibody (H2L2)",
 [Pl([(170,215),(170,125),(105,45)],B,12),Pl([(190,215),(190,125),(255,45)],B,12),L(72,62,132,132,G,9),L(288,62,228,132,G,9),
  L(170,140,190,140,Y,3),L(170,155,190,155,Y,3),L(120,100,134,88,Y,3),L(240,100,226,88,Y,3),O(88,45,9,9,R,R)],
 [("Heavy chain","Do lambi polypeptide chains.",170,190),("Light chain","Do chhoti chains.",265,104),("Antigen-binding site","Variable regions ka tip.",266,45),
  ("Disulfide bonds","Chains ko jodte hain.",180,148),("Antigen","Jise antibody pehchanti hai.",88,45)],
 "Antibody Y-shaped protein hai jisme do heavy aur do light chains hoti hain, isliye H2L2.",
 "B-lymphocytes antibodies banate hain (humoral immunity). Types: IgA, IgM, IgE, IgG.",
 "Colostrum mein IgA abundant hota hai; allergy mein IgE.",
 "Allergy se kaunsa antibody class mainly associated hai?","IgE","IgE mast cells se chemicals release karwane mein involved hai.")
pcr=[Rc(15,85,105,155,R,LR),Rc(135,85,225,155,B,LB),Rc(255,85,345,155,G,LG),T(28,118,"~94°C",R,14),T(146,118,"~50-65°C",B,13),T(272,118,"~72°C",G,14),
 A(107,120,133,120),A(227,120,253,120),Pl([(300,157),(300,200),(60,200)],N,2),A(60,200,60,160),T(120,218,"repeat ~30 cycles",K)]
lesson("pcr","Biology","Biotechnology: Principles and Processes","PCR cycle",pcr,
 [("Denaturation","Heat se dsDNA ke strands alag hote hain.",60,75),("Annealing","Primers complementary sequence par bind karte hain.",180,75),("Extension","Taq polymerase primers se naya DNA banata hai.",300,75),("Repeat","Har cycle mein target DNA lagbhag double.",180,200)],
 "PCR specific DNA segment ko in vitro amplify karta hai: denaturation, annealing, extension. Temperatures typical values hain; annealing primer par depend karta hai.",
 "Taq polymerase Thermus aquaticus se aata hai aur thermostable hai. Do primer sets use hote hain.",
 "PCR mein helicase nahi lagta; heat strands alag karti hai.",
 "Extension step ka enzyme?","Taq DNA polymerase","High temperature par active rehta hai.")
lesson("pyramid","Biology","Ecosystem","Pyramid of energy",
 [Rc(30,180,330,215,G,LG),Rc(75,140,285,175,Y,LY),Rc(120,100,240,135,R,LR),Rc(155,60,205,95,P,LR),T(150,202,"10000 J"),T(160,162,"1000 J"),T(163,122,"100 J"),T(168,82,"10 J"),O(330,30,16,16,Y,Y),A(318,45,295,170,Y)],
 [("Producers (T1)","Solar energy ko chemical energy mein badalte hain.",45,198),("Primary consumers (T2)","Herbivores.",90,158),("Secondary consumers (T3)","Carnivores.",132,118),("Tertiary consumers (T4)","Top carnivores is example mein.",214,75)],
 "Har trophic level par sirf lagbhag 10% energy agle level tak jaati hai (10 per cent law); numbers illustrative hain.",
 "Pyramid of energy hamesha upright hota hai. Sea mein biomass pyramid generally inverted.",
 "Number aur biomass pyramids inverted ho sakte hain, energy pyramid nahi.",
 "1000 J producer level par ho to secondary consumer tak lagbhag kitna?","10 J","T1 1000 → T2 100 → T3 10.")
lesson("growth","Biology","Organisms and Populations","Population growth curves",
 axes("time","N")+[Pl(fn(40,190,lambda x:200-6*math.exp((x-40)/45)),R,3),Pl(fn(40,330,lambda x:205-130/(1+math.exp(-(x-175)/28))),G,3),L(40,75,335,75,K,1)],
 [("Exponential (J-shaped)","Resources unlimited: dN/dt = rN.",150,128),("Logistic (S-shaped)","Resources limited: dN/dt = rN(K−N)/K.",235,95),("Carrying capacity K","Environment jitni population support kare.",70,75)],
 "Unlimited resources mein J-shaped, limited resources mein sigmoid (Verhulst-Pearl logistic) growth.",
 "Logistic model zyada realistic maana jata hai. r = intrinsic rate of natural increase.",
 "N = K par logistic growth rate zero hota hai, maximum nahi. Maximum N = K/2 par.",
 "Logistic growth mein dN/dt maximum kab?","N = K/2","rN(1−N/K) ek parabola hai jiska peak K/2 par hai.")

# ---------------- PHYSICS ----------------
lesson("lens","Physics","Ray Optics","Convex lens: parallel rays",
 [L(15,120,345,120,K,1),O(180,120,13,90,B,LB)]+[A(20,y,180,y,Y) for y in (80,120,160)]+[L(180,80,330,140,R),L(180,160,330,100,R),L(180,120,345,120,R),O(280,120,4,4,R,R),A(180,205,280,205,N),A(280,205,180,205,N),T(225,222,"f")],
 [("Principal axis","Optical centre se guzarne wali reference line.",40,120),("Optical centre O","Thin lens mein yahan se ray undeviated.",180,120),("Principal focus F","Axis ke parallel rays yahan converge.",280,103),("Incident rays","Principal axis ke parallel.",60,80),("Convex lens","Air mein glass ka converging lens.",180,32)],
 "Convex lens principal axis ke parallel rays ko focus F par converge karta hai.",
 "1/v − 1/u = 1/f; convex lens ka f positive. Power P = 1/f (metre), unit dioptre.",
 "Lens formula mein minus hai, mirror formula mein plus. Denser surrounding medium mein lens diverging ban sakta hai.",
 "f = 25 cm wale convex lens ki power?","+4 D","P = 1/0.25 m = +4 D.")
lesson("prism","Physics","Optics","Refraction through a prism",
 [Pl([(180,30),(80,200),(280,200)],B,2,True,LB),A(30,170,130,115,R),L(130,115,230,115,R),A(230,115,335,170,R),L(130,115,90,92,K,1),L(230,115,270,92,K,1),L(130,115,200,155,K,1),L(230,115,160,155,K,1),L(130,115,190,81,K,1)],
 [("Prism angle A","Do refracting faces ke beech angle.",180,55),("Incident ray","Pehli face par aati ray.",60,154),("Refracted ray","Prism ke andar.",180,103),("Emergent ray","Doosri face se bahar.",305,154),("Normal","Surface ke perpendicular reference.",92,90)],
 "Prism mein ray do baar refract hoti hai aur base ki taraf deviate hoti hai.",
 "A = r1 + r2; δ = i + e − A. Minimum deviation par i = e aur ray base ke parallel (equilateral/isosceles case).",
 "Deviation angle ko emergence angle mat samjho.",
 "Minimum deviation par r1 aur r2 ka relation?","r1 = r2 = A/2","Symmetry se i = e, isliye r1 = r2.")
lesson("ydse","Physics","Wave Optics","Young's double slit",
 [Rc(90,20,96,95,N,N),Rc(90,105,96,135,N,N),Rc(90,145,96,220,N,N),L(300,20,300,220,N,4),O(25,120,8,8,Y,Y),L(33,120,90,100,Y),L(33,120,90,140,Y),L(96,100,300,70,R),L(96,140,300,70,R),L(96,120,300,120,K,1)]+[Rc(304,y-6,318,y+6,Y,Y,1) for y in (45,70,95,120,145,170,195)],
 [("Source S","Coherent illumination ka source.",25,100),("Slit S1","Secondary coherent source.",80,98),("Slit S2","Doosra coherent source.",80,142),("Point P","Yahan path difference se bright/dark decide hota hai.",300,70),("Central maximum","Path difference zero.",335,120),("Distance D","Slits se screen tak.",200,120)],
 "Do coherent sources ki waves superpose karke bright aur dark fringes banati hain.",
 "Fringe width β = λD/d. Bright: Δx = nλ; dark: Δx = (n+½)λ.",
 "Poora setup water mein daalne par λ ghatta hai, isliye β bhi ghatta hai.",
 "d double karein to β?","Aadha","β ∝ 1/d.")
lesson("vt","Physics","Motion in a Straight Line","Velocity–time graph",
 axes("t","v")+[Pl([(40,205),(120,70),(230,70),(300,205)],B,3),Pl([(120,70),(120,205)],K,1),Pl([(230,70),(230,205)],K,1)],
 [("Uniform acceleration","Positive slope.",72,150),("Uniform velocity","Zero slope, a = 0.",175,70),("Uniform retardation","Negative slope.",270,147),("Area under graph","Displacement deta hai.",175,145)],
 "v–t graph ka slope acceleration aur signed area displacement hota hai.",
 "Distance = areas ke magnitudes ka sum; displacement = signed areas ka sum.",
 "x–t graph ka slope velocity hai; v–t ka slope acceleration. Confuse mat karo.",
 "0 se 10 m/s, 2 s mein: displacement?","10 m","Triangle area = ½ × 2 × 10.")
lesson("incline","Physics","Laws of Motion","Block on a rough incline",
 [Pl([(40,200),(320,200),(320,60)],N,2,True,LG),Pl([(160,140),(214,113),(194,73),(140,100)],N,2,True,LY),A(177,107,177,190,R,3),A(177,107,140,32,B,3),A(177,107,240,75,G,3),A(177,107,214,181,K,1),T(70,196,"θ",N,13)],
 [("Weight mg","Vertically downward.",177,197),("Normal reaction N","Surface ke perpendicular.",132,26),("Friction f","Sliding tendency ke opposite: incline ke upar.",250,70),("mg cos θ","Perpendicular component.",226,188),("Angle θ","Horizontal se incline.",85,185)],
 "Incline par weight ko plane ke parallel (mg sin θ) aur perpendicular (mg cos θ) components mein todo.",
 "Rest par block ke liye f = mg sin θ (limit μs N). Angle of repose: tan θ = μs.",
 "Static friction hamesha μN nahi hota; μN uski maximum value hai.",
 "Frictionless incline par acceleration?","g sin θ","Plane ke along sirf mg sin θ force hai.")
lesson("dipole","Physics","Electrostatics","Electric dipole field lines",
 [L(115,120,245,120,K,1)]+[Pl(arc(180,120,65,h,180,360),B,2) for h in (35,80)]+[Pl(arc(180,120,65,h,0,180),B,2) for h in (35,80)]+[A(172,y,192,y,B) for y in (85,40,155,200)]+[A(105,120,40,120,B),A(320,120,255,120,B),O(115,120,15,15,R,LR),O(245,120,15,15,B,LB),T(109,125,"+",R,18),T(241,125,"−",B,18)],
 [("Positive charge","Field lines yahan se nikalti hain.",115,148),("Negative charge","Field lines yahan khatam.",245,148),("Field line","Tangent field ki direction batata hai.",135,65),("Dipole axis","Dono charges ko jodne wali line.",160,120)],
 "Field lines + charge se shuru hokar − charge par khatam hoti hain.",
 "p = q(2a), direction −q se +q. Short dipole: axial E = 2kp/r³, equatorial E = kp/r³.",
 "Dipole moment ki direction field lines ke ulti (− se +) hai. Field lines kabhi cross nahi karti.",
 "Same r par E_axial : E_equatorial (short dipole)?","2 : 1","Axial 2kp/r³, equatorial kp/r³.")
lesson("wheatstone","Physics","Current Electricity","Wheatstone bridge",
 [resistor(60,120,180,40),resistor(180,40,300,120),resistor(60,120,180,200),resistor(180,200,300,120),L(180,40,180,100),O(180,120,20,20,G,W),T(175,125,"G",G,14),L(180,140,180,200),
  Pl([(60,120),(25,120),(25,228),(170,228)],N,2),Pl([(190,228),(335,228),(335,120),(300,120)],N,2),L(170,215,170,238,N,3),L(190,221,190,235,N,5),T(103,70,"P"),T(245,70,"Q"),T(103,182,"R"),T(245,182,"S")],
 [("Node A","Battery ek terminal se juda.",60,105),("Node C","Battery ke doosre terminal se.",300,105),("Node B","P aur Q ka junction.",180,24),("Node D","R aur S ka junction.",202,196),("Galvanometer","Balance par zero deflection.",210,120),("Battery","Circuit ko EMF deti hai.",152,216)],
 "Balanced bridge mein B aur D same potential par hote hain, isliye galvanometer mein current zero.",
 "Balance condition: P/Q = R/S. Meter bridge isi principle par hai.",
 "Balance condition galvanometer resistance aur cell EMF par depend nahi karti.",
 "P=10 Ω, Q=20 Ω, R=15 Ω. Balance ke liye S?","30 Ω","S = QR/P = 20×15/10.")
lesson("solenoid","Physics","Magnetic Effects of Current and Magnetism","Current-carrying solenoid",
 [O(x,120,11,45,Y,None,3) for x in range(100,270,21)]+[A(60,120,310,120,B,3),Pl(arc(180,100,150,75,180,360),B,1.5),Pl(arc(180,140,150,75,0,180),B,1.5),A(200,25,160,25,B),A(200,215,160,215,B)],
 [("Turns","Current-carrying loops.",100,68),("Field inside","Nearly uniform, axis ke along.",180,106),("North pole","Field lines bahar nikalti hain.",320,120),("South pole","Field lines andar jaati hain.",45,120),("Field outside","Lines N se S lautti hain.",180,25)],
 "Lamba solenoid bar magnet jaisa behave karta hai. Andar field nearly uniform hota hai.",
 "Long solenoid: B = μ0 n I (n = turns per unit length); ends par lagbhag aadha.",
 "n total turns nahi, turns per metre hai. B radius par depend nahi karta (ideal long solenoid).",
 "n aur I dono double karein to B?","4 guna","B ∝ nI.")
lesson("photo","Physics","Dual Nature","Photoelectric effect: stopping potential vs frequency",
 [A(40,150,335,150),A(40,225,40,18),T(318,143,"ν",K),T(46,22,"V₀",K),L(120,150,300,50,B,3),L(40,194,120,150,K,1),L(180,150,330,66,G,3)],
 [("Metal A line","Slope h/e.",235,86),("Metal B line","Parallel; zyada work function.",300,100),("Threshold frequency ν0","V0 = 0 wala intercept.",120,165),("Intercept −φ/e","Extrapolated y-intercept.",55,194)],
 "eV0 = hν − φ. V0 vs ν straight line hai.",
 "Slope h/e sab metals ke liye same. Intensity se saturation current badalta hai, V0 nahi.",
 "ν < ν0 par intensity kitni bhi ho, emission nahi.",
 "Do metals ki V0–ν lines ka relation?","Parallel","Dono ka slope h/e hai.")

# ---------------- CHEMISTRY ----------------
lesson("porbitals","Chemistry","Atomic Structure","s and p orbital shapes",
 [O(50,120,32,32,B,LB),A(5,120,95,120,K,1),A(50,165,50,75,K,1)]+
 sum(([A(cx-52,120,cx+52,120,K,1),A(cx,175,cx,65,K,1)] for cx in (165,295)),[])+
 [O(142,120,23,15,R,LR),O(188,120,23,15,B,LB),O(295,97,15,23,R,LR),O(295,143,15,23,B,LB),T(36,200,"s"),T(158,200,"px"),T(288,200,"py")],
 [("s orbital","Spherical, non-directional.",50,88),("px orbital","x-axis ke along do lobes.",198,104),("py orbital","y-axis ke along.",318,95),("Nodal plane","p orbital mein nucleus se guzarta plane jahan probability zero.",165,145)],
 "Orbital woh region hai jahan electron milne ki probability high hoti hai; boundary surface diagram shape dikhata hai.",
 "Angular nodes = l; radial nodes = n − l − 1. Colours yahan wave function ke opposite phase dikhate hain.",
 "Lobe ke + / − sign charge nahi, wave function phase hain.",
 "3p orbital mein radial aur angular nodes?","1 radial, 1 angular","n−l−1 = 1, l = 1.")
lesson("methane","Chemistry","Chemical Bonding","Methane: tetrahedral geometry",
 [L(180,110,180,35,B,4),L(180,110,95,160,B,4),Pl([(180,110),(212,194),(198,200)],B,1,True,N)]+[L(180+t*90-t*3,110+t*25+t*8,180+t*90+t*3,110+t*25-t*8,B,2) for t in (.3,.45,.6,.75)]+[O(180,110,20,20,N,N),O(180,35,15,15,G,G),O(95,160,15,15,G,G),O(208,202,15,15,G,G),O(272,136,15,15,G,G),T(176,115,"C",W,13),T(176,39,"H",W),T(91,164,"H",W),T(204,206,"H",W),T(268,140,"H",W),T(195,75,"≈109.5°",K)],
 [("Central carbon","sp³ hybridised; chaar sigma bonds.",157,104),("Hydrogen","Tetrahedron ke corners par.",157,30),("Bond in plane","Simple line.",132,138),("Bond toward viewer","Solid wedge.",176,172),("Bond away","Dashed bond.",240,102)],
 "CH4 mein chaar equivalent C–H bonds tetrahedrally arranged hain; wedge-dash 3D shape dikhata hai.",
 "sp³, bond angle 109.5°, dipole moment zero.",
 "CH4 square planar nahi hai. NH3 (107°) aur H2O (104.5°) mein lone pairs angle ghatate hain.",
 "CH4 ka dipole moment?","Zero","Symmetrical bond dipoles cancel ho jaate hain.")
lesson("water","Chemistry","Chemical Bonding","Water: bent shape and lone pairs",
 [L(180,110,100,180,B,5),L(180,110,260,180,B,5),O(180,110,24,24,R,R),O(100,180,18,18,G,G),O(260,180,18,18,G,G),O(143,68,13,24,P,LR),O(217,68,13,24,P,LR),T(175,115,"O",W,14),T(96,185,"H",W),T(256,185,"H",W),T(160,165,"104.5°",N,13)]+[O(x,y,2.5,2.5,N,N) for x,y in ((143,60),(143,76),(217,60),(217,76))],
 [("Oxygen","sp³; 2 bond pairs + 2 lone pairs.",180,140),("Lone pairs","Zyada space lete hain.",143,35),("Hydrogen","Bonded atoms.",70,180),("Bond angle","≈104.5°.",180,185)],
 "Water ki electron-pair geometry tetrahedral aur molecular shape bent hai.",
 "Repulsion order: lp–lp > lp–bp > bp–bp.",
 "Shape poochha ho to 'bent', electron geometry 'tetrahedral'. Dono alag hain.",
 "H2O ka angle CH4 se chhota kyun?","Do lone pairs ka zyada repulsion","Lone pairs bond pairs ko paas dhakelte hain.")
lesson("cell","Chemistry","Electrochemistry","Daniell cell",
 [Rc(30,110,140,215,N,LB),Rc(220,110,330,215,N,"paleblue"),Rc(65,80,80,190,K,K),Rc(280,80,295,190,Y,Y),Pl([(72,80),(72,35),(160,35)],N,2),Pl([(200,35),(288,35),(288,80)],N,2),O(180,35,20,20,G,W),T(175,40,"V",G,14),A(95,35,135,35,R,3),T(92,27,"e⁻",R,13),Pl([(120,160),(120,85),(240,85),(240,160)],Y,14),T(60,232,"ZnSO₄",K),T(255,232,"CuSO₄",K)],
 [("Zn anode (−)","Zn → Zn²⁺ + 2e⁻ (oxidation).",55,95),("Cu cathode (+)","Cu²⁺ + 2e⁻ → Cu (reduction).",308,95),("Salt bridge","Ions ke through electrical neutrality.",180,85),("Electron flow","Zn se Cu, external wire mein.",115,50),("Voltmeter","Cell potential.",180,10)],
 "Daniell cell galvanic cell hai: chemical energy → electrical energy.",
 "E°cell = 0.34 − (−0.76) = 1.10 V. Salt bridge ke anions anode side, cations cathode side.",
 "Electrolytic cell mein anode positive hota hai; galvanic mein negative.",
 "Salt bridge ke anions kis half-cell mein jaate hain?","Zinc (anode) half-cell","Wahan Zn²⁺ ban kar positive charge badhta hai.")
lesson("sn2","Chemistry","Organic Compounds Containing Halogens","SN2: backside attack",
 [T(15,80,"HO⁻",R,15),A(48,75,85,75,R),O(160,75,8,8,N,N),*[L(x,75,x+6,75,K,2) for x in (120,132,144,170,182,194,206)],L(160,75,160,35),L(160,75,138,108),L(160,75,185,108),T(96,80,"HO",R,13),T(218,80,"Br",G,13),T(155,30,"H"),T(126,122,"H"),T(186,122,"H"),
  T(70,45,"[",N,28),T(245,45,"]‡",N,24),A(180,135,180,165,K),O(180,200,8,8,N,N),L(130,200,172,200),L(188,200,200,175),L(188,200,208,205),L(188,200,200,228),T(105,205,"HO",R,13),T(203,174,"H"),T(212,210,"H"),T(203,234,"H"),T(260,205,"+ Br⁻",G,14)],
 [("Nucleophile","C par leaving group ke opposite side se attack.",30,55),("Transition state","C partially dono groups se bonded; pentacoordinate.",160,55),("Leaving group","Br⁻ bahar jaata hai.",250,80),("Inverted product","Configuration ulti (Walden inversion).",150,185)],
 "SN2 ek hi step mein hota hai: bond banna aur tootna saath-saath. Upar transition state, neeche product (methyl bromide example).",
 "Rate = k[RX][Nu]. Reactivity: methyl > 1° > 2° > 3°.",
 "SN1 carbocation se jaata hai aur 3° fastest; SN2 mein 3° slowest.",
 "SN2 mein stereochemistry ka result?","Inversion of configuration","Nucleophile leaving group ke peeche se attack karta hai.")
lesson("energy","Chemistry","Chemical Kinetics","Energy profile with catalyst",
 axes("reaction progress","Energy")+[Pl([(40,140),(100,140)]+fn(100,260,lambda x:140+(x-100)/160*40-100*math.sin(math.pi*(x-100)/160))+[(320,180)],N,3),Pl(fn(100,260,lambda x:140+(x-100)/160*40-55*math.sin(math.pi*(x-100)/160)),G,3),L(40,140,190,140,K,1)],
 [("Reactants","Initial energy level.",65,128),("Transition state","Energy maximum.",175,47),("Catalysed path","Lower activation energy.",180,108),("Products","Yahan lower energy: exothermic.",300,168)],
 "Reactants ko activation energy barrier paar karni hoti hai. Catalyst kam Ea wala alternate path deta hai.",
 "Catalyst ΔH, ΔG aur equilibrium constant nahi badalta.",
 "Ea(backward) = Ea(forward) − ΔH; sign ka dhyan rakho.",
 "Catalyst equilibrium position badalta hai?","Nahi","Forward aur backward dono rates equally badhti hain.")
lesson("firstorder","Chemistry","Chemical Kinetics","First-order kinetics plot",
 axes("t","ln[A]")+[L(40,60,310,185,B,3),Pl([(130,102),(130,144),(220,144)],K,1)],
 [("Intercept ln[A]0","t = 0 value.",55,55),("Slope = −k","Straight line ka slope.",145,135),("Straight line","First order ki pehchaan.",265,155)],
 "ln[A] = ln[A]0 − kt, isliye ln[A] vs t straight line.",
 "t½ = 0.693/k, initial concentration par depend nahi karta.",
 "log10[A] plot ka slope −k/2.303 hota hai, −k nahi.",
 "k = 0.0693 s⁻¹ ho to t½?","10 s","0.693/0.0693.")
lesson("octahedral","Chemistry","Coordination Compounds","Octahedral complex [ML6]",
 [Pl([(100,95),(225,95),(260,145),(135,145)],K,1,True),L(180,120,180,35,B,3),L(180,120,180,205,B,3)]+[L(180,120,x,y,B,3) for x,y in ((100,95),(225,95),(260,145),(135,145))]+[O(180,120,18,18,N,N)]+[O(x,y,13,13,G,G) for x,y in ((180,35),(180,205),(100,95),(225,95),(260,145),(135,145))]+[T(175,125,"M",W,12)]+[T(x-4,y+4,"L",W) for x,y in ((180,35),(180,205),(100,95),(225,95),(260,145),(135,145))],
 [("Central metal ion","Lewis acid.",150,118),("Ligand","Electron pair donor.",70,95),("Axial position","Upar aur neeche.",215,35),("Equatorial plane","Chaar ligands.",285,145),("Coordinate bond","Ligand se metal ko lone pair.",198,75)],
 "Coordination number 6 par commonly octahedral geometry milti hai.",
 "Octahedral crystal field mein d orbitals t2g (neeche) aur eg (upar) mein split hote hain. d²sp³ inner, sp³d² outer orbital.",
 "Coordination number donor atoms ginta hai, ligands nahi: [Co(en)3]³⁺ ka CN 6 hai.",
 "[Co(en)3]³⁺ mein coordination number?","6","en bidentate hai: 3 × 2.")

# ---------------- BIOLOGY (more chapters) ----------------
def box(cx,cy,s,w=110,f=LB,c=B,h=24,size=10):
    return [Rc(cx-w/2,cy-h/2,cx+w/2,cy+h/2,c,f,1.5),T(cx-len(s)*size*0.28,cy+size*0.35,s,N,size)]
def bio(id,ch,title,shapes,parts,summary,neet,trap,q,a,why): lesson(id,"Biology",ch,title,shapes,parts,summary,neet,trap,q,a,why)
def flow(id,ch,title,steps,*rest,extra=()):
    """steps: (box text, name, explanation). Two columns: down the left, then down the right."""
    sh=list(extra); parts=[]; half=(len(steps)+1)//2
    pos=[(95,28+i*(188/max(half-1,1))) if i<half else (265,28+(i-half)*(188/max(half-1,1))) for i in range(len(steps))]
    for i,((s,n,t),(x,y)) in enumerate(zip(steps,pos)):
        sh+=box(x,y,s,140); parts.append((n,t,x-70,y))
        if i+1<len(steps):
            u,v=pos[i+1]
            sh.append(A(x,y+13,u,v-13) if u==x else A(x+71,y,u-71,v))
    bio(id,ch,title,sh,parts,*rest)

flow("taxa","The Living World","Taxonomic hierarchy (human)",
 [("Animalia","Kingdom","Sabse upar wali category yahan."),("Chordata","Phylum","Notochord wale animals."),("Mammalia","Class","Mammary glands aur hair."),("Primata","Order","Monkeys, apes, humans."),("Hominidae","Family","Related genera."),("Homo","Genus","Related species ka group."),("sapiens","Species","Basic unit of classification.")],
 "Kingdom se species tak jaate hue members kam aur similarity zyada hoti hai.","Plants mein phylum ki jagah Division use hota hai.","Species ka naam akela 'sapiens' nahi, Homo sapiens (binomial) hai.","Order aur genus ke beech kaunsi category?","Family","Sequence: Class, Order, Family, Genus.")
bio("phage","Biological Classification","Bacteriophage",
 [Pl([(180,20),(220,45),(220,90),(180,115),(140,90),(140,45)],P,3,True,LR),Pl(fn(158,202,lambda x:68+16*math.sin((x-158)/5)),N,2),Rc(170,115,190,175,B,LB),Rc(155,175,205,187,N,N)]+[Pl([(x0,187),(x1,200),(x2,228)],N,3) for x0,x1,x2 in ((160,120,105),(170,150,145),(190,210,215),(200,240,255))],
 [("Head","Protein capsid.",180,22),("Genetic material","Head ke andar DNA.",180,68),("Sheath","Contract hokar DNA inject karne mein help.",180,145),("Base plate","Fibres yahan jude hote hain.",205,181),("Tail fibres","Host bacterium se attach karte hain.",108,220)],
 "Bacteriophage bacteria ko infect karne wala virus hai.","Viruses obligate intracellular parasites hain. Bacteriophages usually dsDNA wale.","Virus Whittaker ki five kingdom classification mein shamil nahi hain.","TMV mein genetic material kya hai?","RNA","Tobacco mosaic virus RNA virus hai.")
flow("moss","Plant Kingdom","Moss life cycle (alternation of generations)",
 [("Spore (n)","Spore","Germinate hokar protonema."),("Protonema (n)","Protonema","Juvenile filament stage."),("Leafy gametophyte (n)","Gametophyte","Dominant stage."),("Sex organs (n)","Antheridia + archegonia","Gametes mitosis se."),("Zygote (2n)","Zygote","Fertilisation ke liye water chahiye."),("Sporophyte (2n)","Sporophyte","Gametophyte par dependent."),("Meiosis in capsule","Meiosis","Haploid spores bante hain.")],
 "Haploid gametophyte aur diploid sporophyte baari-baari aate hain.","Bryophytes mein dominant phase gametophyte; pteridophytes mein sporophyte.","Moss mein meiosis sporophyte ke capsule mein hota hai, gametes mitosis se bante hain.","Protonema haploid hai ya diploid?","Haploid","Ye spore se banta hai.")
bio("symmetry","Animal Kingdom","Radial vs bilateral symmetry",
 [O(90,120,65,f=LB,c=B)]+[L(90-70*math.cos(a),120-70*math.sin(a),90+70*math.cos(a),120+70*math.sin(a),R,1.5) for a in (0,math.pi/3,2*math.pi/3)]+[O(270,120,45,85,G,LG),L(270,25,270,218,R,2),O(255,65,7,7,N,N),O(285,65,7,7,N,N),T(60,232,"radial",K),T(245,234,"bilateral",K)],
 [("Radial plane","Central axis se koi bhi plane do barabar halves.",150,120),("Radial example","Coelenterates, ctenophores, adult echinoderms.",90,75),("Single plane","Sirf ek plane left aur right banata hai.",270,150),("Bilateral example","Annelids, arthropods, chordates.",300,100)],
 "Symmetry body ke halves ka arrangement batati hai.","Adult echinoderm radial, larva bilateral. Sponges mostly asymmetrical.","Echinoderm larva ko radial mat likho.","Platyhelminthes ki symmetry?","Bilateral","Wo pehle bilaterally symmetrical, acoelomate animals mein hain.")
def cells(x0,w,h,y,n,ny): return sum(([Rc(x0+i*w,y,x0+(i+1)*w,y+h,B,LB,1.5),O(x0+i*w+w/2,y+ny,6,6,N,N)] for i in range(n)),[])
bio("epithelium","Structural Organisation in Animals and Plants","Simple epithelia",
 cells(20,35,14,60,3,7)+cells(135,30,30,45,3,15)+cells(245,24,60,28,4,47)+[L(15,74,130,74,G,4),L(130,75,230,75,G,4),L(240,88,345,88,G,4),T(35,110,"squamous",K),T(150,110,"cuboidal",K),T(260,115,"columnar",K)],
 [("Squamous","Flat cells: alveoli aur blood vessel walls.",70,45),("Cuboidal","Cube jaise: kidney tubules, gland ducts.",180,28),("Columnar","Lambe cells: stomach aur intestine lining.",293,18),("Basement membrane","Cells iske upar tike hote hain.",180,77)],
 "Simple epithelium ek hi layer ka hota hai.","PCT mein cuboidal epithelium with microvilli (brush border).","Compound epithelium multilayered hota hai; uska secretion/absorption mein role limited hai.","Alveoli mein kaunsa epithelium?","Simple squamous","Patli layer se gas diffusion aasaan.")
def leaf():
    s=[Rc(30,35,330,50,N,LY,1),Rc(30,195,330,210,N,LY,1)]
    s+=[Rc(x,52,x+22,110,G,LG,1.5) for x in range(32,310,27)]
    s+=[O(x,y,13,11,G,LG) for x in range(50,320,42) for y in (130,170) if not 140<x<220]
    return s+[O(180,148,30,30,N,W),O(180,138,10,10,B,LB),O(180,160,10,10,Y,LY),O(95,210,9,7,G,G),O(115,210,9,7,G,G),Pl([(101,206),(105,210),(109,206)],N,1)]
bio("leaf","Plant Physiology","Dicot leaf (T.S.)",leaf(),
 [("Upper epidermis","Cuticle ke saath protective layer.",40,42),("Palisade parenchyma","Zyada chloroplast: main photosynthesis.",70,80),("Spongy parenchyma","Air spaces se gas exchange.",92,150),("Xylem","Vascular bundle mein upar ki taraf.",180,138),("Phloem","Neeche ki taraf.",180,160),("Stoma","Guard cells se gherta pore; transpiration.",105,225)],
 "Dorsiventral leaf mein mesophyll palisade aur spongy mein bata hota hai.","Dicot leaf mein usually abaxial (lower) surface par zyada stomata.","Monocot (isobilateral) leaf mein palisade-spongy differentiation nahi hota.","Water transport kaunsa tissue karta hai?","Xylem","Phloem food translocate karta hai.")
bio("digestive","Human Physiology","Human digestive system",
 [Pl([(175,8),(175,70)],Y,8),O(192,92,32,22,R,LR),O(140,78,40,22,P,LR),O(150,100,8,11,G,G),O(205,118,30,8,Y,LY),Pl([(120,128),(120,205),(150,212)],B,12),Pl([(120,128),(240,128),(240,205),(195,215),(190,235)],B,12),
  Pl([(180,108),(150,138),(215,150),(145,162),(215,176),(145,188),(175,200),(150,210)],G,6),L(120,212,108,228,N,4),A(175,10,175,40,N)],
 [("Oesophagus","Food ko stomach tak le jaata hai.",175,50),("Liver","Bile banata hai.",112,72),("Gall bladder","Bile store karta hai.",150,101),("Stomach","Protein digestion shuru (pepsin).",203,88),("Pancreas","Enzymes aur hormones.",222,119),("Small intestine","Digestion complete aur maximum absorption.",215,163),("Large intestine","Water absorption.",240,192),("Vermiform appendix","Caecum se juda chhota tube.",108,228)],
 "Alimentary canal mouth se anus tak; glands enzymes aur bile dete hain.","Small intestine ke parts: duodenum, jejunum, ileum. Villi surface area badhate hain.","Bile mein digestive enzyme nahi hota; wo fats emulsify karta hai.","Bile kahan banta hai?","Liver","Gall bladder sirf store aur concentrate karta hai.")
bio("anther","Reproduction","Anther (T.S.)",
 [O(x,y,72,48,N,LG,3) for x,y in ((105,70),(255,70),(105,170),(255,170))]+[O(x,y,52,32,P,LR) for x,y in ((105,70),(255,70),(105,170),(255,170))]+[Rc(160,70,200,170,N,LY),O(180,120,12,12,B,LB)]+[O(x+dx,y+dy,7,7,Y,Y) for x,y in ((105,70),(255,70),(105,170),(255,170)) for dx,dy in ((-20,-5),(0,8),(20,-6))],
 [("Epidermis","Outer wall layer.",105,23),("Endothecium + middle layers","Protection aur dehiscence.",55,70),("Tapetum","Developing pollen ko nutrition.",135,95),("Pollen grains","Male gametophyte.",105,78),("Connective + vascular tissue","Dono lobes ko jodta hai.",180,120)],
 "Typical anther bilobed aur tetrasporangiate hota hai.","Wall ki sabse andar wali layer tapetum; cells often multinucleate.","Microspore mother cell 2n, microspore n.","Pollen ko nourish kaun karta hai?","Tapetum","Ye dense cytoplasm wali innermost wall layer hai.")
bio("fertilisation","Reproduction","Double fertilisation",
 [O(180,115,80,105,N,LY,3),O(180,100,12,12,R,R),O(202,100,12,12,R,R),O(180,185,18,22,P,W),O(180,185,7,7,P,P),Pl([(120,238),(140,215),(160,200)],G,9),O(166,182,6,6,B,B),O(174,140,6,6,B,B),A(166,182,176,184,B),A(174,140,180,112,B)],
 [("Pollen tube","Synergid ke through do male gametes laata hai.",128,230),("Syngamy","Male gamete + egg = zygote (2n).",196,190),("Triple fusion","Male gamete + 2 polar nuclei = PEN (3n).",222,95),("Male gametes","Dono haploid.",160,140),("Embryo sac","Jahan dono fusions hote hain.",180,20)],
 "Angiosperm mein ek gamete egg se aur doosra central cell se fuse karta hai.","PEN se triploid endosperm, zygote se embryo. Ye angiosperms ki khaas feature hai.","Triple fusion mein teen haploid nuclei hain, isliye 3n.","Endosperm ki ploidy?","3n","Ek male gamete aur do polar nuclei.")
bio("mendel","Genetics and Evolution","Monohybrid cross (F2 Punnett square)",
 [Rc(110,60,310,220,N,W),L(210,60,210,220),L(110,140,310,140),Rc(110,60,210,140,G,LG),Rc(210,60,310,140,G,LG),Rc(110,140,210,220,G,LG),Rc(210,140,310,220,Y,LY),T(150,105,"TT",N,18),T(248,105,"Tt",N,18),T(150,185,"Tt",N,18),T(248,185,"tt",N,18),T(156,50,"T",B,18),T(256,50,"t",B,18),T(85,106,"T",R,18),T(87,186,"t",R,18),T(20,25,"F1 × F1 :  Tt × Tt",N,13)],
 [("Male gametes","T aur t.",235,44),("Female gametes","T aur t.",72,100),("Homozygous tall","TT.",125,75),("Heterozygous tall","Tt, do boxes.",295,75),("Dwarf","tt: recessive phenotype.",295,205)],
 "F2 phenotype ratio 3 tall : 1 dwarf, genotype ratio 1 : 2 : 1.","Test cross: unknown dominant × homozygous recessive.","Phenotype aur genotype ratio alag hain.","F2 mein heterozygous ka fraction?","1/2","4 mein se 2 boxes Tt.")
def ped():
    sq=lambda x,y,f: Rc(x-14,y-14,x+14,y+14,N,f); ci=lambda x,y,f: O(x,y,14,14,N,f)
    return [sq(130,50,W),ci(230,50,W),L(144,50,216,50),L(180,50,180,100),L(90,100,270,100),L(90,100,90,126),L(180,100,180,126),L(270,100,270,126),sq(90,140,W),ci(180,140,N),sq(270,140,W),T(20,54,"I",N,14),T(20,145,"II",N,14)]
bio("pedigree","Genetics and Evolution","Pedigree (autosomal recessive)",ped(),
 [("Unaffected male","Square. Yahan carrier (Aa).",108,35),("Unaffected female","Circle. Carrier (Aa).",252,35),("Mating line","Dono parents ko jodti hai.",180,50),("Affected daughter","Filled symbol: aa.",180,168),("Unaffected son","AA ya Aa.",270,168)],
 "Do unaffected parents ki affected daughter autosomal recessive trait batati hai.","X-linked recessive mein affected daughter ke liye father bhi affected hona chahiye.","Filled symbol affected hota hai, carrier nahi.","Agle child ke affected hone ki probability?","1/4","Aa × Aa se aa ka chance 1/4.")
flow("insulin","Biotechnology and Its Applications","Human insulin by rDNA technology",
 [("A & B chain DNA","Genes","Dono chains ke DNA sequences."),("Insert into plasmids","Vectors","E. coli plasmids mein ligation."),("Transform E. coli","Host","Alag-alag cultures."),("Chains produced","Expression","A aur B chains alag banti hain."),("Extract and purify","Purification","Chains nikaali jaati hain."),("Disulfide bonds","Assembly","Chains jodkar humulin.")],
 "Eli Lilly ne 1983 mein A aur B chains alag bana kar disulfide bonds se jodi.","Proinsulin mein extra C peptide hota hai jo mature insulin mein nahi.","Insulin chains peptide bond se nahi, disulfide bonds se judi hain.","Mature insulin mein kaunsa peptide nahi hota?","C peptide","Processing mein hat jaata hai.")
bio("foodweb","Ecology and Environment","A simple food web",
 sum((box(x,y,s,80,LG,G) for s,x,y in (("Grass",180,215),("Grasshopper",80,150),("Rabbit",280,150),("Frog",80,85),("Snake",180,85),("Hawk",280,25))),[])+[A(160,203,95,163),A(200,203,265,163),A(80,137,80,98),A(121,85,139,85),A(260,138,205,98),A(280,137,280,38),A(200,72,260,38)],
 [("Producer","Grass: energy ka entry point.",135,215),("Primary consumers","Grasshopper aur rabbit.",38,150),("Secondary consumer","Frog; snake jab rabbit khaata hai.",38,85),("Tertiary consumer","Snake jab frog khaata hai.",180,63),("Top carnivore","Hawk.",322,25)],
 "Food web kai jude hue food chains ka network hai.","Arrow energy flow ki direction dikhata hai: khaaye jaane wale se khaane wale ki taraf.","Ek organism ek se zyada trophic level par ho sakta hai.","Grass se hawk tak rabbit wali shortest chain mein hawk ka level?","Third trophic level","Grass, rabbit, hawk.")
def cyc():
    return [Pl(arc(180,120,90,90,-90,54),B,22),Pl(arc(180,120,90,90,54,162),G,22),Pl(arc(180,120,90,90,162,234),Y,22),Pl(arc(180,120,90,90,234,270),R,22),A(285,60,300,100,N,3),T(172,124,"cycle",K,12),Pl([(262,140),(320,175)],K,1),T(316,192,"G0",N,12)]
bio("cellcycle","Cell Cycle and Cell Division","Eukaryotic cell cycle",cyc(),
 [("G1","Cell growth; DNA replication ki tayyari.",256,73),("S","DNA replication; DNA content 2C se 4C.",194,209),("G2","Mitosis ki tayyari.",95,97),("M","Mitosis aur cytokinesis.",153,34),("G0","Quiescent stage.",338,172)],
 "Interphase = G1 + S + G2; uske baad M phase.","S phase mein chromosome number same rehta hai, DNA double hota hai.","Interphase resting phase nahi, metabolically active hai.","24 ghante ke human cell cycle mein M phase lagbhag?","1 ghanta","Baaki zyada time interphase.")
def chrom(x,y,c): return [L(x-8,y-14,x+8,y+14,c,5),L(x+8,y-14,x-8,y+14,c,5)]
def mitosis():
    s=[O(x,y,75,52,N,LY) for x,y in ((90,62),(270,62),(90,175),(270,175))]
    s+=[O(90,62,35,30,P,None)]+chrom(75,62,R)+chrom(105,62,B)
    s+=chrom(270,45,R)+chrom(270,80,B)+[L(195,62,262,45,K,1),L(195,62,262,80,K,1),L(345,62,278,45,K,1),L(345,62,278,80,K,1)]
    s+=[Pl([(x,160),(x-d,175),(x,190)],c,4) for x,d,c in ((55,12,R),(75,12,B),(105,-12,R),(125,-12,B))]
    s+=[O(x,175,22,30,P,LR) for x in (240,300)]+[L(270,123,270,227,N,2),T(60,122,"prophase",K),T(235,122,"metaphase",K),T(58,236,"anaphase",K),T(232,236,"telophase",K)]
    return s
bio("mitosis","Cell Cycle and Cell Division","Mitosis stages",mitosis(),
 [("Prophase","Chromosomes condense; spindle banna shuru.",35,35),("Metaphase","Chromosomes equator par.",215,30),("Anaphase","Centromere split; chromatids opposite poles.",35,160),("Telophase","Nuclear envelope dobara banta hai.",215,150)],
 "Mitosis se do genetically identical daughter cells bante hain.","Chromosome morphology study ke liye metaphase best.","Centromere anaphase mein split hota hai, metaphase mein nahi.","Sister chromatids kab alag hote hain?","Anaphase","Centromere split hokar opposite poles jaate hain.")
def meio():
    s=[O(180,35,45,30,N,LY)]+chrom(165,35,R)+chrom(195,35,B)+[O(x,120,45,30,N,LY) for x in (100,260)]+chrom(100,120,R)+chrom(260,120,B)
    for x,c in ((50,R),(135,R),(225,B),(310,B)): s+=[O(x,205,28,25,N,LY),L(x,192,x,218,c,5)]
    return s+[A(150,58,115,92),A(210,58,245,92),A(80,148,55,180),A(120,148,132,180),A(240,148,228,180),A(280,148,305,180)]
bio("meiosis","Cell Cycle and Cell Division","Meiosis overview (2n = 2)",meio(),
 [("Diploid parent cell","S phase ke baad har chromosome ke do chromatids.",135,30),("Meiosis I","Homologous chromosomes alag: reductional division.",180,100),("Two haploid cells","Chromatids abhi jude.",100,93),("Meiosis II","Sister chromatids alag.",180,165),("Four haploid cells","Gametes ya spores.",50,235)],
 "Ek replication aur do divisions se chaar haploid cells.","Crossing over pachytene mein; bivalents zygotene mein synapsis se.","Meiosis I aur II ke beech DNA replication nahi hota.","Chromosome number kab aadha hota hai?","Meiosis I","Homologues alag hote hain.")
flow("glycolysis","Respiration in Plants","Glycolysis",
 [("Glucose (6C)","Glucose","Start molecule."),("Glucose-6-phosphate","Phosphorylation 1","1 ATP use."),("Fructose-1,6-bisP","Phosphorylation 2","Ek aur ATP use."),("2 triose phosphate","Splitting","6C do 3C mein."),("2 PGA","Energy payoff","NADH aur ATP bante hain."),("2 PEP","Dehydration","Water nikalta hai."),("2 Pyruvate (3C)","Pyruvate","End product.")],
 "Glycolysis cytoplasm mein hoti hai, O2 ki zaroorat nahi. Kuch steps yahan combine kiye hain.","Gross 4 ATP, use 2, net 2 ATP aur 2 NADH per glucose.","Glycolysis mein CO2 release nahi hota.","Net ATP per glucose?","2","4 bante hain, 2 lagte hain.")
flow("krebs","Respiration in Plants","Krebs (TCA) cycle",
 [("Acetyl CoA + OAA","Entry","2C + 4C."),("Citrate (6C)","Citric acid","Pehla product."),("α-Ketoglutarate (5C)","Decarboxylation 1","CO2 aur NADH."),("Succinyl CoA (4C)","Decarboxylation 2","CO2 aur NADH."),("Succinate","GTP step","Substrate level phosphorylation."),("Malate","FADH2 step","Succinate se FADH2."),("OAA (4C)","Regeneration","NADH; cycle dobara.")],
 "Krebs cycle mitochondrial matrix mein chalta hai; OAA regenerate hota hai.","Per acetyl CoA: 3 NADH, 1 FADH2, 1 GTP/ATP, 2 CO2. Glucose ke liye double.","Pyruvate seedha cycle mein nahi jaata; pehle acetyl CoA banta hai.","Ek glucose se cycle kitni baar?","2","Do acetyl CoA bante hain.")
bio("dominance","Plant Growth and Development","Apical dominance and auxin",
 [L(90,220,90,45,G,7),L(90,130,45,100,G,4),L(90,170,125,150,G,3),O(90,35,14,14,Y,Y),L(270,220,270,80,G,7),L(270,80,285,70,R,3),Pl([(270,110),(225,70),(210,40)],G,5),Pl([(270,150),(320,110),(335,75)],G,5),A(110,45,110,110,P),T(55,238,"tip intact",K),T(235,238,"tip removed",K)],
 [("Apical bud","Auxin ka source.",90,35),("Auxin flow","Neeche ki taraf.",110,75),("Suppressed lateral bud","Growth dabi rehti hai.",45,100),("Decapitation","Tip kaat di.",285,70),("Lateral branches","Ab tezi se badhti hain.",222,65)],
 "Apical bud lateral buds ki growth rokta hai.","Tea plantation aur hedge mein decapitation se bushy growth. Gibberellin se bolting, ethylene se ripening.","Lateral growth ko cytokinin promote karta hai, auxin nahi.","Stress hormone kaunsa?","ABA","Abscisic acid stomata band karata hai.")
def lungs():
    return [Pl([(105,10),(105,75)],B,10),Pl([(105,75),(70,115)],B,5),Pl([(105,75),(140,115)],B,5),Pl([(98,50),(45,80),(20,190),(95,185),(98,100)],R,2,True,None),Pl([(112,50),(165,80),(190,190),(118,185),(112,100)],R,2,True,None),Pl([(15,215),(105,195),(195,215)],G,5)]+[O(x,y,24,24,R,LR) for x,y in ((270,75),(305,105),(265,120))]+[L(225,40,260,70,B,4),Pl(arc(282,100,58,58,-60,200),P,3),A(140,115,238,90,K,1)]
bio("lungs","Breathing and Exchange of Gases","Lungs and alveoli",lungs(),
 [("Trachea","C-shaped cartilage rings se supported.",105,30),("Bronchus","Trachea do bronchi mein bat-ti hai.",82,101),("Lung","Double pleura se ghira.",45,150),("Diaphragm","Contract hone par inspiration.",105,195),("Alveoli","Gas exchange ki main site.",280,90),("Capillary","O2 andar, CO2 bahar diffuse.",339,110)],
 "Air trachea, bronchi, bronchioles se hokar alveoli tak jaati hai.","O2 ka 97% RBCs se; CO2 ka 70% bicarbonate ke roop mein.","Normal expiration passive hota hai.","Inspiration mein diaphragm kya karta hai?","Contract hokar flat hota hai","Thoracic volume badhta aur pressure ghatta hai.")
def sarc():
    s=[L(40,50,40,190,N,6),L(320,50,320,190,N,6),L(180,65,180,175,K,2)]
    for y in (75,120,165): s+=[L(40,y-18,140,y-18,B,3),L(220,y-18,320,y-18,B,3),L(105,y,255,y,R,7)]
    return s+[L(105,205,255,205,R,2),T(155,222,"A band",K),L(40,30,105,30,B,2),T(55,22,"½ I band",K)]
bio("sarcomere","Locomotion and Movement","Sarcomere (sliding filament)",sarc(),
 [("Z line","Sarcomere ki boundary.",40,200),("Actin (thin filament)","Z line se juda.",70,57),("Myosin (thick filament)","Cross bridges banata hai.",225,120),("M line","Thick filaments ke beech.",180,185),("H zone","Sirf myosin wala central part.",160,75)],
 "Sarcomere do Z lines ke beech functional unit hai.","Contraction mein I band aur H zone chhote; A band same.","Filaments khud chhote nahi hote, ek doosre par slide karte hain.","Contraction mein kiski length same rehti hai?","A band","Ye myosin ki length ke barabar hai.")
bio("endocrine","Chemical Coordination and Integration","Endocrine glands",
 [O(180,35,28,28,N,LY),Pl([(165,63),(165,75),(120,95),(110,190),(140,190),(145,125),(145,230),(215,230),(215,125),(220,190),(250,190),(240,95),(195,75),(195,63)],N,2,True,None),O(180,38,6,6,R,R),O(195,24,5,5,P,P),O(180,75,13,7,G,G),O(180,105,10,13,Y,Y),O(180,145,24,7,B,B),O(163,160,9,5,R,R),O(197,160,9,5,R,R),O(166,212,7,10,P,P),O(194,212,7,10,P,P)],
 [("Pituitary","Kai tropic hormones; hypothalamus control karta hai.",180,44),("Pineal","Melatonin.",208,20),("Thyroid","T3, T4; iodine chahiye.",155,75),("Thymus","Thymosins.",180,105),("Pancreas","Insulin aur glucagon.",212,143),("Adrenal","Adrenaline, corticoids.",150,160),("Gonads (ovary/testis dono jagah dikhayi)","Sex hormones.",180,212)],
 "Endocrine glands ductless hoti hain; hormones blood mein jaate hain.","Parathyroid thyroid ke peeche; PTH blood Ca2+ badhata hai.","Oxytocin aur vasopressin hypothalamus banata hai, posterior pituitary release karti hai.","Blood glucose ghatane wala hormone?","Insulin","β-cells secrete karte hain.")
bio("reflex","Neural Control and Coordination","Reflex arc",
 [O(255,120,70,85,N,LY),Pl([(230,120),(245,90),(265,110),(285,90),(280,150),(260,130),(245,150)],K,2,True,None),O(30,60,18,18,R,LR),Rc(15,165,75,205,R,LR),Pl([(48,60),(160,50),(250,100)],B,4),O(160,50,9,9,B,LB),Pl([(250,100),(262,135)],P,4),Pl([(262,135),(180,185),(75,185)],G,4),A(100,55,135,52,B),A(150,185,115,185,G)],
 [("Receptor","Stimulus detect karta hai.",30,60),("Afferent neuron","Sensory signal spinal cord tak.",105,55),("Dorsal root ganglion","Sensory neuron ki cell body.",160,50),("Interneuron","Grey matter mein connection.",256,117),("Efferent neuron","Motor signal bahar.",175,186),("Effector","Muscle ya gland.",45,185)],
 "Reflex arc stimulus par tez, involuntary response ka raasta hai.","Knee jerk monosynaptic reflex hai; interneuron har reflex mein zaroori nahi.","Sensory dorsal root se andar, motor ventral root se bahar.","Motor neuron kis root se nikalta hai?","Ventral root","Dorsal sensory, ventral motor.")
bio("male","Human Reproduction","Male reproductive system",
 [O(180,55,42,30,Y,LY),O(155,95,18,12,P,LR),O(180,118,22,15,G,LG),O(100,190,24,30,R,LR),Pl([(80,165),(70,190),(85,220),(100,222)],P,7),Pl([(100,222),(75,215),(60,100),(130,70),(180,105)],B,4),Pl([(180,85),(180,150),(230,190),(275,215)],N,5)],
 [("Testis","Sperm aur testosterone.",100,190),("Epididymis","Sperm storage aur maturation.",72,195),("Vas deferens","Sperm ko aage le jaata hai.",62,100),("Seminal vesicle","Fructose-rich fluid.",150,95),("Urinary bladder","Urine store; reproductive organ nahi.",180,45),("Prostate","Seminal plasma mein secretion.",200,118),("Urethra","Urine aur semen ka common raasta.",250,202)],
 "Schematic mein ek side ke ducts dikhaye hain; structures paired hote hain.","Sperm pathway: seminiferous tubules, rete testis, vasa efferentia, epididymis, vas deferens.","Vasa efferentia aur vas deferens alag hain.","Sperm maturation kahan?","Epididymis","Yahan motility milti hai.")
bio("female","Human Reproduction","Female reproductive system",
 [Pl([(145,70),(215,70),(195,160),(188,175),(172,175),(165,160)],R,3,True,LR),Pl([(148,75),(100,50),(60,60),(48,90)],P,7),Pl([(212,75),(260,50),(300,60),(312,90)],P,7),O(75,125,24,17,Y,LY),O(285,125,24,17,Y,LY),L(172,178,170,230,N,3),L(188,178,190,230,N,3)]+[L(48,90,x,105,P,2) for x in (35,50,65)],
 [("Ovary","Ova aur ovarian hormones.",75,125),("Fimbriae","Ovum collect karte hain.",35,108),("Fallopian tube","Ampulla mein fertilisation.",100,50),("Uterus","Implantation aur foetal development.",180,110),("Cervix","Uterus ka lower narrow part.",180,170),("Vagina","Birth canal ka part.",180,212)],
 "Ovum ovary se fimbriae ke through fallopian tube mein jaata hai.","Uterus wall: perimetrium, myometrium, endometrium.","Fertilisation uterus mein nahi, ampulla mein.","Implantation kis layer mein?","Endometrium","Blastocyst yahin embed hota hai.")
bio("menstrual","Human Reproduction","Menstrual cycle hormones",
 [A(30,200,345,200),A(30,200,30,20),Pl(fn(35,335,lambda x:192-130*math.exp(-((x-175)/13)**2)),R,3),Pl(fn(35,335,lambda x:188-95*math.exp(-((x-155)/28)**2)-55*math.exp(-((x-252)/35)**2)),B,3),Pl(fn(35,335,lambda x:193-105*math.exp(-((x-255)/36)**2)),G,3),L(180,25,180,205,K,1),L(35,196,85,196,R,6),T(28,218,"day 1",K),T(170,218,"14",K),T(312,218,"28",K)],
 [("LH surge","Ovulation trigger karta hai.",175,62),("Estrogen","Follicular phase mein peak.",140,108),("Progesterone","Corpus luteum se; luteal phase mein high.",258,88),("Ovulation","Lagbhag day 14 (28-day cycle).",180,190),("Menstrual phase","Din 1 se lagbhag 3-5 (axis par red bar).",60,180)],
 "Curves relative trend dikhate hain, exact values nahi.","Fertilisation na ho to corpus luteum degenerate, progesterone gir kar menstruation.","Har cycle 28 din ka nahi hota.","Ovulation kis hormone ke surge se?","LH","Mid-cycle peak follicle rupture karata hai.")
bio("iud","Reproductive Health","IUD in the uterus",
 [Pl([(90,40),(270,40),(205,175),(198,215),(162,215),(155,175)],R,3,True,LR),Pl([(90,45),(40,30)],P,7),Pl([(270,45),(320,30)],P,7),L(135,70,225,70,Y,7),L(180,70,180,150,Y,7),L(180,150,176,230,N,1.5)]+[L(173,y,187,y+4,N,2) for y in range(88,135,9)],
 [("Uterus","IUD yahan trained professional lagata hai.",115,75),("IUD arms","T-shaped frame.",225,70),("Copper wire","Cu ions sperm motility aur fertilising capacity ghatate hain.",196,108),("Thread","Check aur removal ke liye.",176,205)],
 "Intra uterine devices effective reversible contraceptive hain.","Cu-releasing: CuT, Cu7, Multiload 375. Hormone-releasing: Progestasert, LNG-20.","IUD STI se protection nahi deta; condom deta hai.","Copper-releasing IUD ka example?","CuT","Multiload 375 bhi.")
def radial():
    s=box(180,120,"Ancestral marsupial",130,LY,Y); parts=[("Common ancestor","Ek hi ancestral stock.",115,120)]
    for t,x,y,e in (("Marsupial mole",70,35,"Burrowing, zameen ke andar."),("Numbat",180,22,"Insect khaane wala."),("Flying phalanger",290,35,"Pedon par glide."),("Wombat",90,210,"Burrowing herbivore."),("Kangaroo",270,210,"Open land par hopping grazer.")):
        s+=box(x,y,t,105)+[A(180+(x-180)*.2,108 if y<120 else 132,x,y+13 if y<120 else y-13)]; parts.append((t,e,x-52,y))
    return s,parts
_s,_p=radial()
bio("radiation","Evolution","Adaptive radiation in Australian marsupials",_s,_p,
 "Ek ancestor se alag habitats mein alag forms: adaptive radiation.","Darwin's finches bhi adaptive radiation. Marsupial aur placental similarity convergent evolution.","Ye forms ek doosre se line mein evolve nahi hue.","Divergent evolution se kaunse organs?","Homologous organs","Common origin, alag function.")
bio("sewage","Microbes in Human Welfare","Sewage treatment",
 box(95,30,"Filtration",130)+box(95,85,"Sedimentation",130)+box(95,140,"Aeration tank",130)+box(95,195,"Settling tank",130)+box(280,140,"Sludge digester",125,LY,Y)+box(280,195,"Effluent release",125,LG,G)+[A(95,43,95,72),A(95,98,95,127),A(95,153,95,182),A(160,190,218,148),A(160,195,216,195),A(120,182,120,153,R,1.5),T(125,170,"inoculum",K,9)],
 [("Filtration","Primary: floating debris hatata hai.",30,30),("Sedimentation","Primary: grit aur primary sludge.",30,85),("Aeration tank","Secondary: aerobic microbes flocs banate hain.",30,140),("Settling tank","Activated sludge baithta hai; thoda wapas inoculum.",30,195),("Anaerobic digester","Sludge se biogas.",280,115),("Effluent release","BOD kam hone par nadi mein.",280,222)],
 "Sewage treatment mein microbes organic matter ghatate hain. Settling ke baad effluent release hota hai aur bacha sludge digester jaata hai.","BOD zyada = organic pollution zyada. Biogas: methane, H2S, CO2.","Primary treatment physical hai, secondary biological.","Flocs kya hain?","Bacteria aur fungal filaments ke masses","Ye organic matter consume karte hain.")
def plasmid():
    s=[O(180,120,80,80,N,None,5),Pl(arc(180,120,80,80,-60,20),R,10),Pl(arc(180,120,80,80,160,250),B,10),Pl(arc(180,120,80,80,95,130),Y,10),Pl(arc(180,120,80,80,45,75),G,10)]
    for name,d in (("EcoRI",-90),("BamHI",-35),("SalI",-5),("PvuII",45),("PstI",200),("PvuI",232)):
        c,n=math.cos(math.radians(d)),math.sin(math.radians(d)); s+=[L(180+72*c,120+72*n,180+92*c,120+92*n),T(180+106*c-14,120+104*n+4,name)]
    return s+[T(152,124,"pBR322",N,14)]
bio("pbr322","Biotechnology: Principles and Processes","Cloning vector pBR322",plasmid(),
 [("tetR","Tetracycline resistance; BamHI aur SalI sites.",238,65),("ampR","Ampicillin resistance; PstI aur PvuI sites.",115,73),("ori","Replication yahan se shuru.",150,194),("rop","Replication proteins ka code.",220,189),("EcoRI site","Restriction site (tetR ke bahar).",180,40)],
 "pBR322 E. coli cloning vector hai; map simplified hai aur scale par nahi.","BamHI par insert daalne se tetR inactive: insertional inactivation.","Recombinant us case mein ampicillin par ugta hai, tetracycline par nahi.","PstI par insert daalne se kaunsa resistance jayega?","Ampicillin","PstI ampR ke andar hai.")
bio("speciesarea","Biodiversity and Conservation","Species-area relationship",
 axes("area","species")+[Pl(fn(45,310,lambda x:200-22*(x-40)**0.35),B,3),L(70,185,300,55,G,3)],
 [("S = CA^Z","Normal scale par rectangular hyperbola.",250,42),("log S = log C + Z log A","Log scale par straight line.",150,140),("Slope Z","Regression coefficient.",275,69),("Species richness S","Y-axis.",40,60)],
 "Area badhne par species richness badhti hai, par ek limit tak; dono curves ek hi plot par schematic hain.","Z usually 0.1-0.2; poore continents ke liye 0.6-1.2. Alexander von Humboldt.","Relation linear sirf log scale par hai.","Frugivorous birds ke continental data mein Z lagbhag?","1.15","Bade area par slope steep hota hai.")

SUBJECT_REVIEW="Pending subject-expert review"
def build():
    books=json.load(open(f"{ROOT}/app/src/main/assets/books.json"))
    names={(r[0],r[1]) for r in books}
    for d in D:
        assert (d["subject"],d["chapter"]) in names,(d["id"],d["chapter"])
        for l in d["labels"]: assert 0<=l["x"]<=360 and 0<=l["y"]<=240,(d["id"],l["name"])
    assert len({d["id"] for d in D})==len(D)
    json.dump(D,open(f"{ROOT}/app/src/main/assets/diagrams.json","w"),ensure_ascii=False,separators=(",",":"))
    # class level: by NCERT chapter; broad catalogue entries span both classes
    c11={"The Living World","Biological Classification","Plant Kingdom","Animal Kingdom","Cell Structure and Function","Plant Physiology","Human Physiology","Structural Organisation in Animals and Plants","Morphology of Flowering Plants","Anatomy of Flowering Plants","Cell Cycle and Cell Division","Photosynthesis","Respiration in Plants","Plant Growth and Development","Breathing and Exchange of Gases","Body Fluids and Circulation","Excretory Products and Their Elimination","Locomotion and Movement","Neural Control and Coordination","Chemical Coordination and Integration",
      "Units & Dimensions","Kinematics","Laws of Motion","Work, Energy and Power","Rotational Motion","Gravitation","Properties of Solids and Liquids","Thermodynamics (Physics)","Kinetic Theory of Gases","Oscillations and Waves","Motion in a Straight Line","Motion in a Plane","Solids","Fluids","Thermal Properties",
      "Mole Concept","Redox Reactions","Periodic Table","Chemical Bonding","Atomic Structure","Chemical Thermodynamics","Equilibrium","Chemical Equilibrium","Ionic Equilibrium","p-Block Elements","Purification and Characterisation of Organic Compounds","Some Basic Principles of Organic Chemistry","Organic Reaction Mechanism (GOC)","Hydrocarbons"}
    both={"Experimental Skills","p-Block Elements","Principles Related to Practical Chemistry","Human Physiology","Structural Organisation in Animals and Plants"}
    both-={"Human Physiology","Structural Organisation in Animals and Plants"}
    os.makedirs(f"{ROOT}/docs",exist_ok=True)
    with open(f"{ROOT}/docs/DIAGRAM_COVERAGE_TRACKER.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["subject","class","chapter_in_app","diagram_count","diagrams","status","review"])
        for s,ch,*_ in books:
            ds=[d["title"] for d in D if d["subject"]==s and d["chapter"]==ch]
            w.writerow([s,"11 & 12" if ch in both else ("11" if ch in c11 else "12"),ch,len(ds),"; ".join(ds),"Partial: starter diagrams" if ds else "No diagram yet",SUBJECT_REVIEW if ds else ""])
    cov=len({(d["subject"],d["chapter"]) for d in D})
    print(len(D),"diagrams;",cov,"of",len(books),"catalogue entries")

COL=dict(navy="#243B63",blue="#3C7FB1",green="#3B9368",red="#C45555",gold="#C49A48",grey="#8A93A3",purple="#6A51C8",white="#FFFFFF",paleblue="#DCEEF8",palegreen="#E3F3E8",palered="#F8E0E0",palegold="#FBF0D0")
def preview(out):
    from PIL import Image,ImageDraw,ImageFont
    os.makedirs(out,exist_ok=True); S=2
    def font(n):
        try: return ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",int(n*S))
        except OSError: return ImageFont.load_default()
    cells=[]
    for d in D:
        im=Image.new("RGB",(360*S,260*S),"#FBFCFE"); g=ImageDraw.Draw(im)
        sc=lambda v:v*S
        for s in d["shapes"]:
            k=s[0]
            if k in "la":
                x1,y1,x2,y2=map(sc,s[1:5]); g.line([x1,y1,x2,y2],fill=COL[s[5]],width=int(s[6]*S))
                if k=="a":
                    a=math.atan2(y2-y1,x2-x1)
                    for da in (2.6,-2.6): g.line([x2,y2,x2+9*S*math.cos(a+da),y2+9*S*math.sin(a+da)],fill=COL[s[5]],width=int(s[6]*S))
            elif k in "or":
                box=[sc(s[1]-s[3]),sc(s[2]-s[4]),sc(s[1]+s[3]),sc(s[2]+s[4])] if k=="o" else [sc(v) for v in s[1:5]]
                (g.ellipse if k=="o" else g.rectangle)(box,outline=COL[s[5]],fill=COL[s[6]] if s[6] else None,width=int(s[7]*S))
            elif k=="p":
                pts=[(sc(s[1][i]),sc(s[1][i+1])) for i in range(0,len(s[1]),2)]
                if s[5]: g.polygon(pts,fill=COL[s[5]])
                g.line(pts+([pts[0]] if s[4] else []),fill=COL[s[2]],width=int(s[3]*S),joint="curve")
            else: g.text((sc(s[1]),sc(s[2])),s[3],fill=COL[s[4]],font=font(s[5]),anchor="ls")
        for i,l in enumerate(d["labels"],1):
            x,y=sc(l["x"]),sc(l["y"]); g.ellipse([x-8*S,y-8*S,x+8*S,y+8*S],fill="#111827",outline="white",width=S)
            g.text((x,y),str(i),fill="white",font=font(9),anchor="mm")
        g.text((8,250*S),d["id"],fill="black",font=font(10),anchor="ls"); cells.append(im)
    for n in range(0,len(cells),9):
        sheet=Image.new("RGB",(360*3*S+8,260*3*S+8),"#333")
        for i,c in enumerate(cells[n:n+9]): sheet.paste(c,((i%3)*(360*S+4),(i//3)*(260*S+4)))
        sheet.resize((sheet.width*3//4,sheet.height*3//4)).save(f"{out}/sheet{n//9}.png")

build()
if "--preview" in sys.argv: preview(sys.argv[sys.argv.index("--preview")+1])
