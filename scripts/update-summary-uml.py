"""Append the match summary class diagram to docs/UML.pdf.

Requires reportlab and pypdf. Replaces the previously generated summary page.
"""
from io import BytesIO
from pathlib import Path
from pypdf import PdfReader, PdfWriter
from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor
from reportlab.lib.pagesizes import landscape, letter

root = Path(__file__).resolve().parents[1]
target = root / "docs/UML.pdf"
original = PdfReader(BytesIO(target.read_bytes()))
page = BytesIO()
c = canvas.Canvas(page, pagesize=landscape(letter))
c.setTitle("Match summary class diagram")
c.setFillColor(HexColor("#17283b"))
c.setFont("Helvetica-Bold", 21)
c.drawString(32, 574, "Match summary")
c.setFont("Helvetica", 10)
c.drawString(32, 555, "Class diagram | Francisco Garcia")
def box(x, y, w, title, lines):
    h = 31 + 15 * len(lines)
    c.setFillColor(HexColor("#e7eef6"))
    c.roundRect(x, y-h, w, h, 5, fill=1, stroke=0)
    c.setFillColor(HexColor("#17283b"))
    c.setFont("Helvetica-Bold", 11)
    c.drawString(x+8, y-17, title)
    c.setStrokeColor(HexColor("#9aadc1"))
    c.line(x+8, y-23, x+w-8, y-23)
    c.setFont("Helvetica", 9)
    for i, line in enumerate(lines):
        c.drawString(x+8, y-36-15*i, line)
    return h
def arrow(x1,y1,x2,y2):
    c.setStrokeColor(HexColor("#45617d"))
    c.setLineWidth(1)
    c.setDash(4,3)
    c.line(x1,y1,x2,y2)
    c.setDash()
    import math
    angle=math.atan2(y2-y1,x2-x1)
    for delta in (-0.5,0.5):
        c.line(x2,y2,x2-8*math.cos(angle+delta),y2-8*math.sin(angle+delta))
arrow(195,420,285,420)
arrow(495,420,565,420)
arrow(390,394,390,315)
c.setStrokeColor(HexColor("#45617d"))
c.setDash(4,3)
c.line(495,402,530,402)
c.line(530,402,530,260)
c.setDash()
arrow(530,260,565,260)
box(32,455,163,"ConsoleGame",["- summary() : void"])
box(285,455,210,"MatchSummary",["+ snapshot(players) : List<PlayerStats>","{static}"])
box(565,455,195,"Player",["+ getNumber() : int","+ getCharacters()"])
box(285,315,210,"PlayerStats (record)",["playerNumber, livingUnits, totalUnits","currentHealth, maximumHealth"])
box(565,295,195,"Character",["+ isEliminated() : boolean","+ getCurrentHealth() : int","+ getMaximumHealth() : int"])
c.setFont("Helvetica",10)
c.drawString(32,55,"Dashed arrows indicate dependencies. PlayerStats is nested in MatchSummary.")
c.showPage()
c.save()
page.seek(0)
writer=PdfWriter()
for p in original.pages:
    if "Class diagram | Francisco Garcia" not in (p.extract_text() or ""):
        writer.add_page(p)
writer.add_page(PdfReader(page).pages[0])
with target.open("wb") as out:
    writer.write(out)
