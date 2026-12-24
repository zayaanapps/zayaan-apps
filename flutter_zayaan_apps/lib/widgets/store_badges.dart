import 'dart:math' as math;
import 'package:flutter/material.dart';

/// Modern emerald-teal faceted seal with a crisp rounded checkmark,
/// replacing the dated flat Material verified rosette on Web.
class ZayaanVerifiedSeal extends StatelessWidget {
  final double size;
  final String? semanticLabel;

  const ZayaanVerifiedSeal({
    super.key,
    this.size = 16,
    this.semanticLabel = 'Verified',
  });

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return Semantics(
      label: semanticLabel,
      child: SizedBox(
        width: size,
        height: size,
        child: CustomPaint(
          painter: _VerifiedSealPainter(isDark: isDark),
        ),
      ),
    );
  }
}

class _VerifiedSealPainter extends CustomPainter {
  final bool isDark;

  const _VerifiedSealPainter({required this.isDark});

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    final cx = w / 2;
    final cy = h / 2;
    final minSide = math.min(w, h);
    final outerR = minSide * 0.48;
    final innerR = outerR * 0.84;

    const points = 16;
    final vertices = <Offset>[];
    for (int i = 0; i < points; i++) {
      final angle = (-math.pi / 2) + (i * (2 * math.pi / points));
      final r = i.isEven ? outerR : innerR;
      vertices.add(
        Offset(
          cx + math.cos(angle) * r,
          cy + math.sin(angle) * r,
        ),
      );
    }

    final sealPath = Path();
    final firstMid = Offset(
      (vertices.last.dx + vertices.first.dx) / 2,
      (vertices.last.dy + vertices.first.dy) / 2,
    );
    sealPath.moveTo(firstMid.dx, firstMid.dy);
    for (int i = 0; i < vertices.length; i++) {
      final curr = vertices[i];
      final next = vertices[(i + 1) % vertices.length];
      final mid = Offset((curr.dx + next.dx) / 2, (curr.dy + next.dy) / 2);
      sealPath.quadraticBezierTo(curr.dx, curr.dy, mid.dx, mid.dy);
    }
    sealPath.close();

    final topColor = isDark ? const Color(0xFF28E7AE) : const Color(0xFF0EC78E);
    final midColor = isDark ? const Color(0xFF00B684) : const Color(0xFF00966B);
    final bottomColor =
        isDark ? const Color(0xFF007D5C) : const Color(0xFF006C4A);
    final rimColor = isDark ? const Color(0xFF9DFCE0) : Colors.white;

    final fillPaint = Paint()
      ..shader = LinearGradient(
        colors: [topColor, midColor, bottomColor],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(Rect.fromLTWH(0, 0, w, h));
    canvas.drawPath(sealPath, fillPaint);

    final rimPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = minSide * 0.06
      ..shader = LinearGradient(
        colors: [
          rimColor.withValues(alpha: 0.45),
          Colors.transparent,
        ],
        begin: Alignment.topLeft,
        end: Alignment(0.45, 0.45),
      ).createShader(Rect.fromLTWH(0, 0, w, h));
    canvas.drawPath(sealPath, rimPaint);

    final tickPath = Path()
      ..moveTo(w * 0.30, h * 0.52)
      ..lineTo(w * 0.44, h * 0.66)
      ..lineTo(w * 0.71, h * 0.37);

    final tickPaint = Paint()
      ..color = Colors.white
      ..style = PaintingStyle.stroke
      ..strokeWidth = minSide * 0.135
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.drawPath(tickPath, tickPaint);
  }

  @override
  bool shouldRepaint(covariant _VerifiedSealPainter oldDelegate) =>
      oldDelegate.isDark != isDark;
}

/// Clean translucent emerald ring with a smooth rounded checkmark,
/// replacing flat check_circle icons inside status pills.
class InstalledCheckIcon extends StatelessWidget {
  final double size;
  final Color? color;
  final String? semanticLabel;

  const InstalledCheckIcon({
    super.key,
    this.size = 15,
    this.color,
    this.semanticLabel = 'Installed',
  });

  @override
  Widget build(BuildContext context) {
    final accent = color ?? Theme.of(context).colorScheme.primary;
    return Semantics(
      label: semanticLabel,
      child: SizedBox(
        width: size,
        height: size,
        child: CustomPaint(
          painter: _InstalledCheckPainter(accent: accent),
        ),
      ),
    );
  }
}

class _InstalledCheckPainter extends CustomPainter {
  final Color accent;

  const _InstalledCheckPainter({required this.accent});

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    final minSide = math.min(w, h);
    final center = Offset(w / 2, h / 2);
    final radius = minSide * 0.46;

    final bgPaint = Paint()
      ..shader = LinearGradient(
        colors: [
          accent.withValues(alpha: 0.24),
          accent.withValues(alpha: 0.12),
        ],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(Rect.fromLTWH(0, 0, w, h));
    canvas.drawCircle(center, radius, bgPaint);

    final borderPaint = Paint()
      ..color = accent.withValues(alpha: 0.55)
      ..style = PaintingStyle.stroke
      ..strokeWidth = minSide * 0.08;
    canvas.drawCircle(center, radius, borderPaint);

    final tickPath = Path()
      ..moveTo(w * 0.31, h * 0.52)
      ..lineTo(w * 0.45, h * 0.65)
      ..lineTo(w * 0.70, h * 0.38);

    final tickPaint = Paint()
      ..color = accent
      ..style = PaintingStyle.stroke
      ..strokeWidth = minSide * 0.13
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.drawPath(tickPath, tickPaint);
  }

  @override
  bool shouldRepaint(covariant _InstalledCheckPainter oldDelegate) =>
      oldDelegate.accent != accent;
}
