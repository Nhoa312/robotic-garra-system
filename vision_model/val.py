from ultralytics import YOLO
model = YOLO("best.pt")

#Validation

metrics = model.val(
    data="SURGICAL_DATA/data.yaml",
    split="test",
    imgsz=320,
    batch=16,
    conf=0.25,
    iou=0.45,
    device="0",
    plots=True
)

#Metrics
print("\n GLOBAL METRICS")
print(f"mAP50:     {metrics.box.map50:.4f}")
print(f"mAP50-95:  {metrics.box.map:.4f}")
print(f"Precision: {metrics.box.mp:.4f}")
print(f"Recall:    {metrics.box.mr:.4f}")

print("\n OK")
