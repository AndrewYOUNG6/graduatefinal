Add-Type -AssemblyName System.Drawing

$assetDir = Join-Path $PSScriptRoot '..\assets\icons'
New-Item -ItemType Directory -Path $assetDir -Force | Out-Null

function New-Icon {
  param(
    [string]$Name,
    [string]$Color,
    [string]$Kind,
    [int]$Size = 81
  )

  $bitmap = New-Object System.Drawing.Bitmap($Size, $Size)
  $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
  $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
  $graphics.Clear([System.Drawing.Color]::Transparent)
  $scale = $Size / 81.0
  $pen = New-Object System.Drawing.Pen([System.Drawing.ColorTranslator]::FromHtml($Color), (5 * $scale))
  $pen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
  $pen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
  $pen.LineJoin = [System.Drawing.Drawing2D.LineJoin]::Round
  $brush = New-Object System.Drawing.SolidBrush([System.Drawing.ColorTranslator]::FromHtml($Color))

  function P([double]$x, [double]$y) { New-Object System.Drawing.PointF(($x * $scale), ($y * $scale)) }
  function Rect([double]$x, [double]$y, [double]$w, [double]$h) { New-Object System.Drawing.RectangleF(($x * $scale), ($y * $scale), ($w * $scale), ($h * $scale)) }

  switch ($Kind) {
    'home' {
      $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 14 39), (P 40.5 16), (P 67 39)))
      $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 20 35), (P 20 65), (P 61 65), (P 61 35)))
      $graphics.DrawLine($pen, (P 33 65), (P 33 48)); $graphics.DrawLine($pen, (P 33 48), (P 48 48)); $graphics.DrawLine($pen, (P 48 48), (P 48 65))
    }
    'create' {
      $graphics.DrawEllipse($pen, (Rect 15 15 51 51)); $graphics.DrawLine($pen, (P 40.5 27), (P 40.5 54)); $graphics.DrawLine($pen, (P 27 40.5), (P 54 40.5))
    }
    'spark' {
      $points = [System.Drawing.PointF[]]@((P 40.5 10),(P 47 33),(P 70 40.5),(P 47 48),(P 40.5 71),(P 34 48),(P 11 40.5),(P 34 33))
      $graphics.DrawPolygon($pen, $points); $graphics.DrawLine($pen, (P 61 13), (P 61 25)); $graphics.DrawLine($pen, (P 55 19), (P 67 19))
    }
    'profile' {
      $graphics.DrawEllipse($pen, (Rect 29 12 23 23)); $graphics.DrawArc($pen, (Rect 16 37 49 38), 198, 144)
    }
    'record' {
      $graphics.DrawEllipse($pen, (Rect 13 13 55 55)); $graphics.DrawLine($pen, (P 40.5 25), (P 40.5 42)); $graphics.DrawLine($pen, (P 40.5 42), (P 53 49))
    }
    'gallery' {
      $graphics.DrawRectangle($pen, (18*$scale), (15*$scale), (45*$scale), (51*$scale)); $graphics.DrawEllipse($pen, (Rect 46 24 8 8)); $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 23 57),(P 34 44),(P 43 52),(P 50 43),(P 59 57)))
    }
    'shield' {
      $graphics.DrawPolygon($pen, [System.Drawing.PointF[]]@((P 40.5 11),(P 64 20),(P 61 47),(P 40.5 69),(P 20 47),(P 17 20)))
      $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 29 40),(P 37 48),(P 53 31)))
    }
    'info' {
      $graphics.DrawEllipse($pen, (Rect 14 14 53 53)); $graphics.FillEllipse($brush, (Rect 37.5 25 6 6)); $graphics.DrawLine($pen, (P 40.5 39), (P 40.5 55))
    }
    'help' {
      $graphics.DrawEllipse($pen, (Rect 14 14 53 53)); $graphics.DrawArc($pen, (Rect 31 25 20 20), 195, 255); $graphics.DrawLine($pen, (P 40.5 43), (P 40.5 49)); $graphics.FillEllipse($brush, (Rect 37.5 55 6 6))
    }
    'upload' {
      $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 21 50),(P 21 64),(P 60 64),(P 60 50))); $graphics.DrawLine($pen, (P 40.5 54), (P 40.5 18)); $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 29 30),(P 40.5 18),(P 52 30)))
    }
    'download' {
      $graphics.DrawLine($pen, (P 40.5 16), (P 40.5 51)); $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 28 39),(P 40.5 52),(P 53 39))); $graphics.DrawLine($pen, (P 20 64), (P 61 64))
    }
    'star' {
      $points = [System.Drawing.PointF[]]@((P 40.5 11),(P 49 31),(P 70 33),(P 54 47),(P 59 68),(P 40.5 57),(P 22 68),(P 27 47),(P 11 33),(P 32 31))
      $graphics.DrawPolygon($pen, $points)
    }
    'refresh' {
      $graphics.DrawArc($pen, (Rect 16 16 49 49), 35, 285); $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 58 14),(P 64 27),(P 50 27)))
    }
    'share' {
      $graphics.DrawLine($pen, (P 40.5 52), (P 40.5 17)); $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 29 28),(P 40.5 17),(P 52 28))); $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 22 43),(P 22 65),(P 59 65),(P 59 43)))
    }
    'empty' {
      $graphics.DrawRectangle($pen, (17*$scale), (15*$scale), (47*$scale), (53*$scale)); $graphics.DrawLine($pen, (P 27 29), (P 54 29)); $graphics.DrawLine($pen, (P 27 42), (P 54 42)); $graphics.DrawLine($pen, (P 27 55), (P 45 55))
    }
    'heart' {
      $path = New-Object System.Drawing.Drawing2D.GraphicsPath
      $path.AddBezier((P 40.5 65), (P 33 58), (P 14 46), (P 14 30))
      $path.AddBezier((P 14 30), (P 14 14), (P 34 11), (P 40.5 25))
      $path.AddBezier((P 40.5 25), (P 47 11), (P 67 14), (P 67 30))
      $path.AddBezier((P 67 30), (P 67 46), (P 48 58), (P 40.5 65))
      $graphics.DrawPath($pen, $path); $path.Dispose()
    }
    'heart-filled' {
      $path = New-Object System.Drawing.Drawing2D.GraphicsPath
      $path.AddBezier((P 40.5 65), (P 33 58), (P 14 46), (P 14 30))
      $path.AddBezier((P 14 30), (P 14 14), (P 34 11), (P 40.5 25))
      $path.AddBezier((P 40.5 25), (P 47 11), (P 67 14), (P 67 30))
      $path.AddBezier((P 67 30), (P 67 46), (P 48 58), (P 40.5 65))
      $graphics.FillPath($brush, $path); $path.Dispose()
    }
    'chevron' {
      $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 30 18),(P 52 40.5),(P 30 63)))
    }
    'check' {
      $graphics.DrawLines($pen, [System.Drawing.PointF[]]@((P 17 41),(P 33 57),(P 65 24)))
    }
    'wechat' {
      $graphics.DrawEllipse($pen, (Rect 11 19 42 35)); $graphics.DrawEllipse($pen, (Rect 32 30 38 32)); $graphics.FillEllipse($brush, (Rect 24 33 4 4)); $graphics.FillEllipse($brush, (Rect 38 33 4 4)); $graphics.FillEllipse($brush, (Rect 45 43 4 4)); $graphics.FillEllipse($brush, (Rect 58 43 4 4))
    }
  }

  $output = Join-Path $assetDir $Name
  $bitmap.Save($output, [System.Drawing.Imaging.ImageFormat]::Png)
  $pen.Dispose(); $brush.Dispose(); $graphics.Dispose(); $bitmap.Dispose()
}

$tabs = @(
  @{ name='tab-home'; kind='home' },
  @{ name='tab-create'; kind='create' },
  @{ name='tab-inspiration'; kind='spark' },
  @{ name='tab-profile'; kind='profile' }
)
foreach ($tab in $tabs) {
  New-Icon -Name "$($tab.name).png" -Color '#8A8883' -Kind $tab.kind
  New-Icon -Name "$($tab.name)-active.png" -Color '#1F201D' -Kind $tab.kind
}

$uiIcons = @('record','gallery','shield','info','help','upload','download','star','refresh','share','empty','heart','chevron','check')
foreach ($kind in $uiIcons) { New-Icon -Name "ui-$kind.png" -Color '#4F4E48' -Kind $kind -Size 64 }
New-Icon -Name 'ui-heart-filled.png' -Color '#B04D54' -Kind 'heart-filled' -Size 64
New-Icon -Name 'wechat-white.png' -Color '#FFFFFF' -Kind 'wechat' -Size 64

Write-Output "Generated icons in $assetDir"
